# Client UI Development

Use when: modifying existing Swing views or adding new UI components.

## Key files

| File | Purpose |
|------|---------|
| `ClientLogin.java` | Login window, entry point |
| `FriendList.java` | Friend list + request panels (CardLayout) |
| `FriendChat.java` | 1:1 chat window |
| `RegisterWindow.java` | Registration form |
| `UserInfoPanel.java` | Profile view/edit (CardLayout) |
| `ClientRecevierThread.java` | Background thread dispatching incoming messages to UI |

All in `client/src/com/yychat/view/` (except ClientRecevierThread in `control/`).

## UI architecture

- Window lifecycle: `ClientLogin` -> `FriendList` -> `FriendChat` (each disposes previous)
- `FriendList`: CardLayout with `"cardFriend"` and `"cardRequest"`
- `UserInfoPanel`: CardLayout with `"View"` and `"Edit"`
- Friend labels: fixed `JLabel[50]` array
- Chat windows: `FriendList.hmFriendChat`, key = `"senderIDtoReceiverID"`

## Add a new view

1. Create `JFrame` subclass in `com.yychat.view`
2. Wire into navigation from existing view (button action)
3. If it receives server messages: add `if` block in `ClientRecevierThread.run()`
4. If it sends messages: use `YychatClientConnection.s.getOutputStream()`

## Swing threading

Existing code violates these. New code should follow:

- UI construction/modification on EDT only
- `ClientRecevierThread` is background thread — wrap UI updates in `SwingUtilities.invokeLater()`
- Network I/O should NOT block the EDT (login/register currently do)

## Image assets

All in `images/` relative to working directory:
- Avatars: `0.jpg`–`5.jpg` (cycled via `index % 6`)
- Icons: `login.gif`, `register.gif`, `cancel.gif`, `cancel2.gif`, `clear.gif`
- Background: `windowbackground.jpg`
- Logos: `QQlogo.png`, `QQlogo4.png`
- Friends: `tortoise.gif`, `duck.gif`, `duck1.gif`, `duck2.gif`

## Pitfalls

- `showAllFriend()` expects `" Name1#id1 Name2#id2"` format (leading space, split, start at index 1)
- `FriendChat` key is `recevier+"to"+sender` (reversed from send direction)
- Chat window not open = message silently dropped
- `CardLayout.show()` at `FriendList.java:109` references `"card1"` which doesn't exist (masked bug)
