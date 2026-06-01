# Adding a New Message Type

Use when: implementing any new feature that needs client-server communication.

## Files to touch

1. `client/src/com/yychat/model/MessageType.java` — add constant
2. `server/src/com/yychat/model/MessageType.java` — add identical constant
3. `server/src/com/yychat/control/ServerRecevierThread.java` — add `if` block
4. `client/src/com/yychat/control/ClientRecevierThread.java` — add `if` block
5. A view class in `client/src/com/yychat/view/` — add send logic

## Steps

### 1. Define constant (BOTH copies)

```java
String MY_NEW_TYPE = "22"; // next available number, "18" is unused
```

### 2. Server handler

```java
if(mess.getMessageType().equals(MessageType.MY_NEW_TYPE)) {
    // process, call DBUtil if needed, send response via sendMessage()
}
```

Use `if` not `else if` — existing code uses flat `if` chain. Some flows mutate `messageType` mid-handler.

### 3. Client handler

```java
if(mess.getMessageType().equals(MessageType.MY_NEW_TYPE)) {
    // update UI — wrap in SwingUtilities.invokeLater()
}
```

### 4. Send from view

```java
Message mess = new Message();
mess.setMessageType(MessageType.MY_NEW_TYPE);
mess.setSender(String.valueOf(user.getUserID()));
mess.setRecevier(targetId);
mess.setContent(data);
new ObjectOutputStream(YychatClientConnection.s.getOutputStream()).writeObject(mess);
```

## Pitfalls

- New ObjectOutputStream per send writes header each time — this is the existing pattern, server expects it
- `findSocketByUserName()` returns null if offline — always null-check
- Flat `if` chain: a message mutating its own type can match multiple handlers
