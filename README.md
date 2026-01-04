# 🏦 KubikSuperApp: Banking & Chat Ecosystem

**A Full-Stack FinTech Showcase demonstrating Microservices Integration.**

> **Core Concept:** A secure Banking Core (Java) integrated with a Real-Time Chat Gateway (Go). Users can chat via WebSockets and perform ACID financial transactions directly from the chat interface using Slash Commands.

![Java](https://img.shields.io/badge/Java-Spring_Boot-ED8B00?style=for-the-badge&logo=spring&logoColor=white)
![Go](https://img.shields.io/badge/Go-WebSockets-00ADD8?style=for-the-badge&logo=go&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-ACID-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

## 🏗 Architecture

The system consists of two independent microservices communicating via REST API.

```mermaid
graph LR
    Client([User Browser]) <-->|WebSockets| Go[Go Chat Gateway]
    Go -- HTTP POST /transfer --> Java[Java Banking Core]
    Java -- SQL Transactions --> DB[(PostgreSQL)]
    
    subgraph "Banking Core (Java 17)"
    Java
    DB
    end
    
    subgraph "Chat Service (Go 1.21)"
    Go
    end
```

## ⚡ Key Features

### 1. ☕ Banking Core (Java + Spring Boot)
*   **ACID Transactions:** Financial operations are atomic. Money cannot be lost.
*   **Pessimistic Locking:** Prevents race conditions during concurrent transfers.
*   **Precision Math:** Uses `BigDecimal` for all monetary calculations.
*   **REST API:** Exposes endpoints for account creation and transfers.

### 2. 🔵 Chat Gateway (Go + Gorilla)
*   **Real-Time Communication:** Fast, concurrent WebSocket server handling chat messages.
*   **Command Processor:** Intercepts commands like `/pay` and `/balance`.
*   **Smart Integration:** Acts as a frontend for the Banking Core. If a transfer fails (e.g., insufficient funds in Java), the Chat Bot notifies the user instantly.

## 🎮 How to Play (Demo)

### Commands
*   `/balance` — Check your wallet balance (Go asks Java for data).
*   `/pay [username] [amount]` — Instant transfer (Go triggers ACID transaction in Java).

### Example Workflow
1.  **Alice** logs in. (System auto-creates an account with $1000 bonus).
2.  **Bob** logs in via another tab.
3.  Alice types: `/pay bob 50`.
4.  Bob sees a notification: `🔔 You received 50.00 $ from Alice!`.

## 🚀 How to Run

### Prerequisites
*   Java 17+ (Maven)
*   Go 1.20+
*   Docker (optional, for DB)

### 1. Start Banking Core (Terminal 1)
```bash
cd kubik_bank
# Start Postgres (if using Docker)
docker-compose up -d postgres
# Run App
mvn spring-boot:run
```

### 2. Start Chat Service (Terminal 2)
```bash
cd kubik_chat_lite
go run main.go
```

### 3. Access
Open `http://localhost:3000` in multiple browser tabs.

---
**Developed by Kubiknubika**