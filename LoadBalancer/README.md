# Java Load Balancer Project

## 📌 Project Description

This project simulates a basic **Load Balancer** in Java. It sits between multiple servers and clients, and efficiently distributes incoming client requests to servers using **Static** or **Dynamic Load Balancing** strategies.

---

## ⚙️ Components

- **LoadBalancer.java**  
  Accepts server registrations and client connections. Forwards client requests to appropriate servers using load balancing algorithms.

- **Server.java**  
  Each server supports 4 types of requests:  
  - `LIST`: returns available content  
  - `FILE <filename>`: returns content of a file  
  - `COMP <seconds>`: simulates computation task (keeps server busy)  
  - `STREAM`: simulates constant streaming

- **Client.java**  
  Connects to the load balancer and sends commands. Receives and prints responses from the target server.

---

## 🧠 Load Balancing Algorithms

### 1. Static (Round-Robin)
- Default strategy.
- Servers are selected in a round-robin manner.

### 2. Dynamic (Least Active Load)
- Tracks active tasks per server.
- Clients are routed to the server with the **lowest current load**.

Server chooses the strategy during registration:

```bash
java Server 6000 -v static    # Static registration
java Server 6001 -v dynamic   # Dynamic registration
```

---

## 🚀 How to Compile & Run

### 1. Compile

```bash
javac LoadBalancer.java Server.java Client.java
```

### 2. Run Load Balancer (port: 4000)

```bash
java LoadBalancer
```

### 3. Run One or More Servers

```bash
java Server 6000 -v static
java Server 6001 -v dynamic
```

### 4. Run a Client

```bash
java Client localhost 4000
```

---

## 🧪 Supported Commands (Client Side)

```text
LIST
FILE sample.txt
COMP 5
STREAM
```

---

## 📈 Extensions (Optional Ideas)

- Add `STATUS` command to show current server load
- Add request logging
- Add Web interface for monitoring
- Support for weighted round-robin

---

## 👨‍💻 Authors

- Your Name Here  
- Based on university networking course project

---

## 📚 Resources Used

- [Cloudflare Load Balancing](https://www.cloudflare.com/learning/performance/types-of-load-balancing-algorithms/)
- [Avi Networks](https://avinetworks.com/what-is-load-balancing/)
- [Imperva Load Balancing](https://www.imperva.com/learn/availability/load-balancing-algorithms/)
