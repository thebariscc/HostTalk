<h1 align="center">HostTalk</h1>

<p align="center">
  <b>Your server. Your messages.</b><br>
  A self-hosted desktop messenger for local networks, written in Java.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-23-2F6FED" alt="Java 23">
  <img src="https://img.shields.io/badge/UI-Swing-2F6FED" alt="Swing">
  <img src="https://img.shields.io/badge/Network-TCP%20%2B%20UDP-2F6FED" alt="TCP and UDP">
  <img src="https://img.shields.io/badge/Database-SQLite-2F6FED" alt="SQLite">
  <img src="https://img.shields.io/badge/Tests-JUnit%206-2F6FED" alt="JUnit 6">
  <img src="https://img.shields.io/badge/Build-Maven-2F6FED" alt="Maven">
</p>

![Chat window](docs/chat.png)

One computer runs the server, the others find it on the network and join. There is no cloud service and no internet connection involved: all users and messages stay in a database on the server computer.

The networking, the protocol and the interface are written from scratch with the Java standard library. The only runtime dependency is the SQLite driver.

## Highlights

- **Client-server messaging over TCP sockets** with a small text protocol and one thread per client
- **Automatic server discovery** with UDP broadcast, so nobody has to type an IP address
- **Encrypted messages** with AES-256, on the network and in the database
- **Live message status**: sent ✓, delivered ✓✓ and read ✓✓✓
- **Offline messages** that are delivered as soon as the user logs in
- **Lost connections** are noticed on both sides with a ping every 3 seconds
- **Custom Swing components**: message bubbles, avatars and buttons without a UI library
- Online status, last seen time, unread counts, "typing..." indicator, message history and password change

| Login | Server |
| --- | --- |
| <img src="docs/login.png" width="300" alt="Login form"> | <img src="docs/server.png" width="480" alt="Server window with users and logs"> |

## How it works

```mermaid
flowchart LR
    A["Client"] <-->|"TCP 5555"| S["Server, one thread per client"]
    B["Client"] <-->|"TCP 5555"| S
    S -.->|"UDP 5556 broadcast"| A
    S -.->|"UDP 5556 broadcast"| B
    S <-->|"JDBC"| D[("SQLite")]
```

1. The server announces itself twice a second with a UDP broadcast. Clients listen for it and list the servers they find.
2. After the login, client and server keep one TCP connection open and exchange one line per event:

   | Line | Meaning |
   | --- | --- |
   | `LOGIN\|baris\|password` | Log in |
   | `MSG\|alice\|<encrypted text>` | Send a message to alice |
   | `READ\|alice` | The messages of alice were read |
   | `TYPING\|alice` | Show "typing..." to alice |
   | `PING` | Check that the connection is still alive |

3. The server saves every message, forwards it if the receiver is online and tells the sender when the status changes.
4. If one side hears nothing for 15 seconds, the connection counts as lost and the user goes offline.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 23 |
| User interface | Swing with custom painted components |
| Networking | TCP sockets, UDP broadcast, multithreading |
| Database | SQLite with JDBC and prepared statements |
| Security | AES-256 for messages, SHA-256 for password hashes |
| Tests | JUnit 6 |
| Build | Maven |

## Project structure

| Part | Classes |
| --- | --- |
| Server | `ChatServer`, `ClientHandler`, `Database` |
| Client | `ChatClient`, `Message`, `User` |
| Shared | `Protocol`, `Encryption`, `Discovery` |
| Windows | `StartFrame`, `LoginFrame`, `ChangePasswordFrame`, `ClientFrame`, `ServerFrame` |
| UI components | `Bubble`, `Avatar`, `UserCell`, `RoundButton`, `RoundPanel`, `RoundBorder`, `FormPanel`, `Style` |

## Getting started

You need JDK 23 or newer and an IDE with Maven support, such as IntelliJ IDEA.

1. Clone the repository and open it as a Maven project:

   ```bash
   git clone https://github.com/thebariscc/HostTalk.git
   ```

2. Run `HostTalk.java` and click **Start Server**.
3. Run it again on the same computer or on another one in the same network, and click **Join Chat**.
4. Choose a username and a password and click **Register**.

To open several windows on one computer in IntelliJ IDEA, turn on "Allow multiple instances" in the run configuration. If the server is not found, type its IP address and make sure the firewall allows Java.

## Tests

14 unit tests cover the protocol, the encryption and the database. Run them with:

```bash
mvn test
```

## Limits and next steps

HostTalk is made for a network you trust. The login and the AES key are sent over plain TCP, so the next steps would be:

- TLS for the whole connection
- AES-GCM instead of the default AES mode, and a slow password hash such as Argon2
- Group chats and file sharing
