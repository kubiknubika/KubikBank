package main

import (
	"bytes"
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"strconv"
	"strings"
	"regexp"

	"github.com/gorilla/websocket"
)

var BANK_URL = getEnv("BANK_URL", "http://localhost:8080/api/v1/bank")

// Регулярка для ника (только латиница и цифры)
var validUsername = regexp.MustCompile(`^[a-zA-Z0-9]+$`)

// --- Структуры ---
type Message struct {
	Username string `json:"username"`
	Text     string `json:"text"`
	IsSystem bool   `json:"isSystem"` 
}

// --- Хранилище (State) ---
var upgrader = websocket.Upgrader{CheckOrigin: func(r *http.Request) bool { return true }}
var clients = make(map[*websocket.Conn]string) // Conn -> Username
var broadcast = make(chan Message)

// История сообщений (храним последние 50)
var history = []Message{}

func main() {
	fs := http.FileServer(http.Dir("./"))
	http.Handle("/", fs)
	http.HandleFunc("/ws", handleConnections)

	go handleMessages()

	log.Printf("🚀 KubikChat v2.0 started on :3000")
	log.Fatal(http.ListenAndServe(":3000", nil))
}

func handleConnections(w http.ResponseWriter, r *http.Request) {
	ws, err := upgrader.Upgrade(w, r, nil)
	if err != nil { return }
	defer ws.Close()

	// 1. Регистрация
	var msg Message
	err = ws.ReadJSON(&msg)
	if err != nil { return }
	
	// Валидация ника (только латиница)
	if !validUsername.MatchString(msg.Username) {
		ws.WriteJSON(Message{Username: "System", Text: "❌ Invalid nickname. Only English letters allowed.", IsSystem: true})
		return
	}

	username := msg.Username
	clients[ws] = username
	
	// Отправляем историю новому юзеру
	for _, histMsg := range history {
		ws.WriteJSON(histMsg)
	}
	
	// Приветствие
	welcome := Message{Username: "System", Text: fmt.Sprintf("👋 %s joined the chat", username), IsSystem: true}
	broadcast <- welcome
	
	// Создаем счет в Java (тихо)
	ensureAccountExists(username)

	// 2. Чат-луп
	for {
		var msg Message
		err := ws.ReadJSON(&msg)
		if err != nil {
			delete(clients, ws)
			broadcast <- Message{Username: "System", Text: fmt.Sprintf("🚪 %s left", username), IsSystem: true}
			break
		}
		msg.Username = username

		// Обработка команд
		if strings.HasPrefix(msg.Text, "/") {
			response := processCommand(username, msg.Text)
			ws.WriteJSON(Message{Username: "BankBot", Text: response, IsSystem: true})
		} else {
			broadcast <- msg
		}
	}
}

func handleMessages() {
	for {
		msg := <-broadcast
		
		// Сохраняем в историю
		if len(history) > 50 {
			history = history[1:] // Удаляем старое
		}
		history = append(history, msg)

		// Рассылаем всем
		for client := range clients {
			client.WriteJSON(msg)
		}
	}
}

// --- БОТ И БАНКИНГ ---

func processCommand(user, text string) string {
	parts := strings.Fields(text)
	cmd := parts[0]

	if cmd == "/balance" {
		bal, err := getBalance(user)
		if err != nil { return "❌ Error fetching balance." }
		return fmt.Sprintf("💰 Wallet: %.2f $", bal)
	}

	if cmd == "/pay" {
		if len(parts) != 3 { return "⚠️ Usage: /pay [user] [amount]" }
		target := parts[1]
		amt, _ := strconv.ParseFloat(parts[2], 64)

		if amt <= 0 { return "❌ Amount must be positive." }
		if user == target { return "❌ Cannot pay yourself." }

		// Перевод
		err := makeTransfer(user, target, amt)
		if err != nil {
			return fmt.Sprintf("❌ Transaction Failed. %v", err) // Java вернет причину (нет денег)
		}

		// Уведомляем получателя! (Ищем его в сокетах)
		notifyUser(target, fmt.Sprintf("🔔 You received %.2f $ from %s!", amt, user))

		return fmt.Sprintf("✅ Sent %.2f $ to %s", amt, target)
	}

	return "Available commands: /balance, /pay [user] [amount]"
}

// --- Вспомогательные ---

func notifyUser(username, text string) {
	for conn, name := range clients {
		if name == username {
			conn.WriteJSON(Message{Username: "BankBot", Text: text, IsSystem: true})
			break
		}
	}
}

func getBalance(user string) (float64, error) {
	resp, err := http.Get(fmt.Sprintf("%s/accounts/by-user/%s", BANK_URL, user))
	if err != nil { return 0, err }
	defer resp.Body.Close()
	
	var acc struct { Balance float64 `json:"balance"` }
	json.NewDecoder(resp.Body).Decode(&acc)
	return acc.Balance, nil
}

func ensureAccountExists(user string) {
	payload := map[string]interface{}{"username": user, "fullName": user, "initialBalance": 1000}
	jsonPayload, _ := json.Marshal(payload)
	http.Post(fmt.Sprintf("%s/accounts", BANK_URL), "application/json", bytes.NewBuffer(jsonPayload))
}

func makeTransfer(fromUser, toUser string, amount float64) error {
	// 1. Получаем номера счетов
	acc1, _ := getAccountFull(fromUser)
	acc2, _ := getAccountFull(toUser)
	if acc1 == "" || acc2 == "" { return fmt.Errorf("User not found") }

	// 2. Шлем запрос
	payload := map[string]interface{}{
		"fromAccountNumber": acc1,
		"toAccountNumber": acc2,
		"amount": amount,
	}
	jsonReq, _ := json.Marshal(payload)
	resp, err := http.Post(fmt.Sprintf("%s/transfer", BANK_URL), "application/json", bytes.NewBuffer(jsonReq))
	
	if err != nil { return err }
	if resp.StatusCode != 200 { 
		return fmt.Errorf("Insufficient funds or system error") 
	}
	return nil
}

func getAccountFull(user string) (string, error) {
	resp, err := http.Get(fmt.Sprintf("%s/accounts/by-user/%s", BANK_URL, user))
	if err != nil { return "", err }
	defer resp.Body.Close()
	if resp.StatusCode != 200 { return "", fmt.Errorf("404") }
	var acc struct { AccountNumber string `json:"accountNumber"` }
	json.NewDecoder(resp.Body).Decode(&acc)
	return acc.AccountNumber, nil
}

func getEnv(key, def string) string {
	if v, e := os.LookupEnv(key); e { return v }
	return def
}