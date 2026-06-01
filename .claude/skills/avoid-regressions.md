# Avoiding Regressions

Use when: before making ANY change to this codebase. Checklist of things that silently break.

## Serialization compatibility

Client/server communicate via Java Object Serialization. Breaking it = no communication at all.

- `serialVersionUID` must be `1L` in all model classes on both sides
- Field names, types, order matter for default serialization
- Model classes exist in TWO copies — changes MUST go to both `client/src/com/yychat/model/` and `server/src/com/yychat/model/`
- Do not add `private` to existing package-private fields
- Do not rename fields

## Protocol compatibility

- `MessageType` constants are strings `"1"`–`"21"`. Do not renumber.
- `"18"` (`FLIE_MESSAGE`) is unused — safe to repurpose
- Next available: `"22"`
- Routing uses `if` chain, not `else if`. Order matters if handler mutates `messageType`.

## Typos that MUST be preserved

Embedded in serialization, class names, cross-file references:

| Typo | Where |
|------|-------|
| `recevier` | Message field + getters/setters, FriendChat field |
| `UESR_EXIT_*` | MessageType constants |
| `FLIE_MESSAGE` | MessageType constant |
| `getTelNubmer()` | User getter |
| `ClientRecevierThread` / `ServerRecevierThread` | Class + file names |

## Static state dependencies

Changing these breaks cross-component communication:

- `YychatClientConnection.s` — ALL view classes use for sending
- `ClientLogin.hmFriendList` — ClientRecevierThread uses for routing
- `FriendList.hmFriendChat` — ClientRecevierThread uses for chat delivery
- `ClientLogin.user` — used after login for identity
- `YychatServer.hmSocket` — ServerRecevierThread uses for online lookup

## DB column vs Java field mismatch

DB column: `receiver` (correct). Java field: `recevier` (typo). SQL uses `receiver`. Do NOT "fix" the Java field.

## Verify after changes

1. Both client/server model files identical
2. New message type constants sequential
3. `if` blocks added to both receiver threads for new types
4. Eclipse projects still compile
5. Server starts and accepts connections
6. Client connects, logs in, exchanges messages
