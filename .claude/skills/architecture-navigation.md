# Architecture Navigation

Use when: tracing a feature, finding where something is implemented, understanding project structure.

## Where things live

| Concern | Server | Client |
|---------|--------|--------|
| Entry point | `com.yychatserver.view.StartServer.main()` | `com.yychat.view.ClientLogin.main()` |
| Socket mgmt | `YychatServer` (accept loop) | `YychatClientConnection` (static socket) |
| Msg dispatch | `ServerRecevierThread.run()` | `ClientRecevierThread.run()` |
| DB access | `DBUtil` (all static) | N/A |
| Data model | `com.yychat.model.*` | `com.yychat.model.*` (duplicate) |
| UI | `StartServer` | `view/` package |

## Trace a feature

1. Find the `MessageType` constant in `MessageType.java`
2. Search in `ServerRecevierThread.run()` (server handler)
3. Search in `ClientRecevierThread.run()` (client handler)
4. Find the send side in a view class (look for `ObjectOutputStream` + `writeObject`)
5. If DB involved, find method in `DBUtil.java`

## Touch points by task

- **New feature**: `MessageType.java` (both) -> `ServerRecevierThread` -> `ClientRecevierThread` -> view class -> maybe `DBUtil`
- **Bug fix**: check both model copies match, check `if` chain order
- **DB change**: only `DBUtil.java`
- **UI change**: only `client/src/com/yychat/view/`
