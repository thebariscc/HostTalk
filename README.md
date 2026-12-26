# HostTalk

**Your server. Your messages.**

HostTalk is a self-hosted desktop messenger for local networks, written in Java. One computer runs the server and the others connect to it as clients. All users and messages are stored in a database on the server computer, so it works without the internet or a third-party service.

![Chat window](docs/chat.png)

| Login | Server |
| --- | --- |
| <img src="docs/login.png" width="300" alt="Login form"> | <img src="docs/server.png" width="480" alt="Server window"> |

## Features

- Server and client in the same program
- Automatic server discovery, or manual connection with an IP address
- User registration, login and password change
- Real-time one-to-one chats with message history
- Online status and last seen time
- Offline messages, delivered when the user logs in
- Sent (✓), delivered (✓✓) and read (✓✓✓) ticks
- Unread message counts and a "typing..." indicator
- Encrypted messages, both on the network and in the database
- Detection of lost connections on both sides

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 23 |
| User interface | Swing with custom painted components, no UI libraries |
| Messaging | TCP sockets, one thread per client |
| Server discovery | UDP broadcast |
| Database | SQLite with JDBC |
| Security | AES for messages, SHA-256 for password hashes |
| Tests | JUnit 6 |
| Build | Maven |

## How it works

- The server listens on TCP port 5555 and handles every client in its own thread.
- It announces itself twice a second with a UDP broadcast on port 5556. Clients listen for it and list the servers they find.
- Client and server use a simple text protocol with one line per message:

  ```
  LOGIN|baris|password
  MSG|alice|<encrypted text>
  TYPING|alice
  ```

- The client sends a `PING` every 3 seconds and the server answers it. After 15 seconds of silence the connection counts as lost.
- Every server creates its own AES key on the first start. Users and messages are saved in `hosttalk.db`, the key in `hosttalk.key`.

## Getting started

Requirements: JDK 23 or newer and an IDE with Maven support, such as IntelliJ IDEA.

1. Clone the repository and open it as a Maven project.
2. Run `HostTalk.java` and click **Start Server**. The window shows the IP address of the server.
3. Run it again on the same computer or on another one in the same network, and click **Join Chat**.
4. Select the server, enter a username and a password, and click **Register**.

To run several windows on one computer in IntelliJ IDEA, enable "Allow multiple instances" in the run configuration. If no server is found, enter the IP address manually and make sure the firewall allows Java.

## Tests

The JUnit tests cover the protocol, the database and the encryption.

```
mvn test
```
