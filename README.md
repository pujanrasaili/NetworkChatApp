# NexChat (NetworkChatApp)

A multi-client chat application built with Java sockets, multithreading and Swing. The project includes a graphical chat client and a separate console-based implementation.

[![Java CI](https://github.com/pujanrasaili/NetworkChatApp/actions/workflows/java-ci.yml/badge.svg)](https://github.com/pujanrasaili/NetworkChatApp/actions/workflows/java-ci.yml)

## Features

- Real-time communication between multiple clients
- Dark-themed Swing graphical interface
- Console-based chat application
- Online user list and typing indicators
- Join and departure notifications
- Case-insensitive username uniqueness
- Bounded incoming message parsing
- Registration inactivity timeouts
- UTF-8 text communication
- Asynchronous GUI connection handling
- Connection and disconnection feedback

## Requirements

- JDK 25
- Windows PowerShell or PowerShell 7

No external Java libraries, Maven or Gradle are required.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/pujanrasaili/NetworkChatApp.git
cd NetworkChatApp
```

Compile on Windows:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/build.ps1
```

Compile on Linux with PowerShell 7:

```bash
pwsh -NoProfile -File scripts/build.ps1
```

## Graphical Chat

Start the server:

```bash
java -cp out/nexchat-dev chatgui.Server
```

Keep the server running and open another terminal:

```bash
java -cp out/nexchat-dev chatgui.ChatClientGUI
```

Launch additional clients using different usernames to exchange messages.

The graphical server uses TCP port 6000.

## Console Chat

Start the console server:

```bash
java -cp out/nexchat-dev ChatServer
```

Start a client in another terminal:

```bash
java -cp out/nexchat-dev ChatClient
```

The console server uses TCP port 12345.

Type `quit` to leave the console chat.

The graphical and console servers use separate protocols and are not interchangeable.

## Project Structure

| Path | Purpose |
| --- | --- |
| `src/chatgui/` | Swing client and graphical chat server |
| `src/chatcommon/` | Shared protocol line reader |
| `src/ChatClient.java` | Console chat client |
| `src/ChatServer.java` | Console chat server |
| `tests/` | Automated protocol and networking checks |
| `scripts/` | Build and test automation |
| `.github/workflows/` | Continuous integration |

## Testing

On Windows:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/test.ps1
```

On Linux:

```bash
pwsh -NoProfile -File scripts/test.ps1
```

The project contains five executable test suites with 32 automated checks:

| Suite | Checks |
| --- | ---: |
| Server integration | 4 |
| Protocol validation | 9 |
| Protocol line reader | 9 |
| Registration timeout | 3 |
| Console integration | 7 |

Compilation uses `-Xlint:all -Werror` to enforce a warning-free build.

GitHub Actions automatically runs the test suites on Windows and Ubuntu using Java 25.

## Security and Limitations

- Communication uses unencrypted TCP sockets.
- Usernames identify chat sessions, not authenticated accounts.
- Both servers listen on available network interfaces by default.
- Use only on trusted networks. Do not expose the servers to the public internet.
- Messages are not stored persistently.
- Message delivery acknowledgements are not implemented.
- Incoming lines are bounded to 24 UTF-16 code units for usernames and 2048 for client messages.
- Registration timeouts limit inactivity, not total handshake duration.
- Comprehensive rate limiting, connection limits and slow-client isolation are not implemented.
- Automated tests cover protocol and networking behavior. The Swing interface requires manual testing.

## Release History

See [CHANGELOG.md](CHANGELOG.md).

## Author

Pujan Rasaili
