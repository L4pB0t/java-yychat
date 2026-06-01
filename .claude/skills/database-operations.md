# Database Operations

Use when: adding or modifying any feature that reads from or writes to MySQL.

## Key file

`server/src/com/yychat/control/DBUtil.java` — ALL database operations as static methods.

## Connection

- URL: `jdbc:mysql://127.0.0.1:3306/yychat2022s?useUnicode=true&characterEncoding=utf-8`
- User: `root`, Password: `123456`
- Driver: `com.mysql.jdbc.Driver` (deprecated)
- Single static `Connection` (`DBUtil.conn`) — NOT thread-safe, shared across all threads

## Query pattern

```java
public static SomeReturnType methodName(params) {
    String str = "SELECT/INSERT/UPDATE/DELETE ...";
    PreparedStatement psmt;
    try {
        psmt = conn.prepareStatement(str);
        psmt.setInt(1, value1);
        psmt.setString(2, value2);
        ResultSet rs = psmt.executeQuery(); // or executeUpdate()
        // process rs
    } catch(SQLException e) {
        e.printStackTrace();
    }
    return result;
}
```

## Table schemas (inferred from queries)

| Table | Columns | Notes |
|-------|---------|-------|
| `user` | id (INT PK), username, password (plaintext), email, telnumber | |
| `userrelation` | masteruserid, slaveuserid, relation (always 1) | Bidirectional: 2 rows per friendship |
| `message` | sender, receiver, content, sendtime (TIMESTAMP) | |
| `request` | userid, requestid | Pending friend requests |

## Adding a new query

1. Add static method to `DBUtil.java`
2. Follow existing pattern: `PreparedStatement`, catch `SQLException`, `printStackTrace()`
3. Call from `ServerRecevierThread` or `YychatServer.handleClient()`
4. Never concatenate SQL strings — use `PreparedStatement` parameters

## Pitfalls

- `ResultSet` never explicitly closed
- Many methods lack `finally` blocks
- `userUpdateInfo()` disables `FOREIGN_KEY_CHECKS` — workaround, not a pattern to follow
- No reconnection logic if connection drops
- `saveMessage()` uses `execute()` while others use `executeUpdate()` — inconsistency
