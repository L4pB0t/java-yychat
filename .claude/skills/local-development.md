# Local Development

Use when: compiling, running, debugging the project, or setting up the environment.

## Prerequisites

- Java SE 1.8 (JDK 8)
- MySQL 5.x on `127.0.0.1:3306`
- `mysql-connector-java-5.1.6-bin.jar` (server classpath)
- Eclipse IDE (optional, project files included)

## Database setup

```sql
CREATE DATABASE yychat2022s CHARACTER SET utf8;
USE yychat2022s;

CREATE TABLE user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50),
  password VARCHAR(50),
  email VARCHAR(100),
  telnumber VARCHAR(20)
);

CREATE TABLE userrelation (
  masteruserid INT,
  slaveuserid INT,
  relation INT
);

CREATE TABLE message (
  sender VARCHAR(50),
  receiver VARCHAR(50),
  content TEXT,
  sendtime TIMESTAMP
);

CREATE TABLE request (
  userid INT,
  requestid INT
);
```

Credentials hardcoded in `DBUtil.java:10-12`: `root`/`123456` on `127.0.0.1:3306/yychat2022s`.

## Run with Eclipse

1. Import `client/` and `server/` as separate Java projects
2. Server: add `mysql-connector-java-5.1.6-bin.jar` to build path (path in `.classpath` is `D:/下载/`)
3. Run `com.yychatserver.view.StartServer.main()` (server)
4. Run `com.yychat.view.ClientLogin.main()` (client, separate instances)

## Run from command line

```bash
# Server
cd server
javac -cp .:mysql-connector-java-5.1.6-bin.jar -d bin $(find src -name "*.java")
java -cp bin:mysql-connector-java-5.1.6-bin.jar com.yychatserver.view.StartServer

# Client (separate terminal)
cd client
javac -d bin $(find src -name "*.java")
java -cp bin com.yychat.view.ClientLogin
```

## Notes

- Server must start before clients
- Port 3456 hardcoded in both `YychatServer.java:24` and `YychatClientConnection.java:10`
- No hot-reload / auto-rebuild
- Image assets must be accessible from working directory (`images/` relative path)
- `pwd.txt` in client dir stores remembered credentials
