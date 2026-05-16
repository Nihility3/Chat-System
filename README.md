# Chat System w/ Flowchart

A simple Java socket chat system using I/O streams and TCP sockets.

## Features

- Server accepts multiple clients at the same time
- Users can register and log in
- Clients can send and receive messages
- Messages are broadcast to all logged-in clients
- Previous messages are restored after login
- Users and messages are saved in local `data/` files

## Project Structure

```text
src/chat/ChatServer.java
src/chat/ChatClient.java
src/chat/UserStore.java
src/chat/MessageStore.java
src/chat/Message.java
```

## Compile

```powershell
javac -d out src/chat/*.java
```

## Run Server

```powershell
java -cp out chat.ChatServer
```

The server listens on port `5000` by default.

## Run Client

Open another terminal for each client:

```powershell
java -cp out chat.ChatClient
```

Optional host and port:

```powershell
java -cp out chat.ChatClient localhost 5000
```

## Client Commands

After logging in, type a message and press Enter.

```text
/quit
```

Disconnects the client.

## Flowchart

```mermaid
flowchart TD
    A["Start Server"] --> B["Open ServerSocket"]
    B --> C["Wait for Client Connection"]
    C --> D["Create Client Thread"]
    D --> E["Register or Login"]
    E --> F{"Authenticated?"}
    F -- "No" --> E
    F -- "Yes" --> G["Send Previous Messages"]
    G --> H["Listen for Client Messages"]
    H --> I{"Message Received?"}
    I -- "No" --> J["Client Disconnects"]
    I -- "Yes" --> K["Save Message"]
    K --> L["Broadcast to All Clients"]
    L --> H
    J --> C
```

