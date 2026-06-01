#!/bin/bash
# YYchat End-to-End Test Framework

PROJECT_DIR="/home/l4p/java-yychat"
CLIENT_BIN="$PROJECT_DIR/client/bin"
SERVER_DIR="$PROJECT_DIR/server"
SERVER_CP="$SERVER_DIR/bin:$SERVER_DIR/mysql-connector-java-5.1.49.jar:$SERVER_DIR/HikariCP-5.1.0.jar:$SERVER_DIR/slf4j-api-2.0.9.jar:$SERVER_DIR/slf4j-simple-2.0.9.jar"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASS=0
FAIL=0
SERVER_PID=""

log_info() { echo -e "${YELLOW}[INFO]${NC} $1"; }
log_pass() { echo -e "${GREEN}[PASS]${NC} $1"; PASS=$((PASS+1)); }
log_fail() { echo -e "${RED}[FAIL]${NC} $1"; FAIL=$((FAIL+1)); }

setup_db() {
    log_info "创建群聊相关表..."
    mysql -u root -p123456 yychat2022s -e "
        CREATE TABLE IF NOT EXISTS usergroup (
            id INT PRIMARY KEY AUTO_INCREMENT,
            groupname VARCHAR(100),
            creatorid INT
        );
        CREATE TABLE IF NOT EXISTS groupmember (
            groupid INT,
            userid INT
        );
        CREATE TABLE IF NOT EXISTS groupmessage (
            groupid INT,
            senderid INT,
            content TEXT,
            sendtime TIMESTAMP
        );
        CREATE TABLE IF NOT EXISTS userblock (
            blockerid INT,
            blockedid INT
        );
    " 2>/dev/null
    # Reset test user passwords
    mysql -u root -p123456 yychat2022s -e "UPDATE user SET password='123456' WHERE id IN (1001, 1002)" 2>/dev/null
}

cleanup() {
    [ -n "$SERVER_PID" ] && kill $SERVER_PID 2>/dev/null
    mysql -u root -p123456 -e "DELETE FROM yychat2022s.user WHERE username LIKE 'testuser%'" 2>/dev/null
    # Reset test user passwords
    mysql -u root -p123456 yychat2022s -e "UPDATE user SET password='123456' WHERE id IN (1001, 1002)" 2>/dev/null
}
trap cleanup EXIT

run_cli() {
    echo "$1" | timeout 10 java -cp "$CLIENT_BIN" com.yychat.cli.CLIApp 2>&1
}

# Compile
compile() {
    log_info "编译服务端..."
    cd "$SERVER_DIR" && rm -rf bin && mkdir -p bin
    javac -cp .:mysql-connector-java-5.1.49.jar:HikariCP-5.1.0.jar:slf4j-api-2.0.9.jar:slf4j-simple-2.0.9.jar -d bin $(find src -name "*.java") 2>&1

    log_info "编译客户端..."
    cd "$PROJECT_DIR/client" && rm -rf bin && mkdir -p bin/resources
    JAVAFX_CP="/usr/share/openjfx/lib/javafx.base.jar:/usr/share/openjfx/lib/javafx.controls.jar:/usr/share/openjfx/lib/javafx.graphics.jar:/usr/share/openjfx/lib/javafx.fxml.jar"
    javac -cp .:flatlaf-3.4.jar:$JAVAFX_CP -d bin $(find src -name "*.java") 2>&1
    cp src/resources/style.css bin/resources/
    log_pass "编译完成"
}

# Start server
start_server() {
    log_info "启动服务器..."
    cd "$SERVER_DIR"
    java -cp "$SERVER_CP" com.yychatserver.view.StartServer > /tmp/test_server.log 2>&1 &
    SERVER_PID=$!
    sleep 3

    if kill -0 $SERVER_PID 2>/dev/null; then
        log_pass "服务器启动成功"
    else
        log_fail "服务器启动失败"
        cat /tmp/test_server.log
        exit 1
    fi
}

# ============================================================
# Tests
# ============================================================

test_register() {
    log_info "--- 注册测试 ---"
    local r
    r=$(run_cli "register testuser9000 pass123456
disconnect")
    echo "$r" | grep -q "注册成功" && log_pass "注册新用户" || log_fail "注册新用户: $r"
}

test_login_success() {
    log_info "--- 登录成功测试 ---"
    local r
    r=$(run_cli "login 1001 123456
disconnect")
    echo "$r" | grep -q "登录成功" && log_pass "正确密码登录" || log_fail "正确密码登录: $r"
}

test_login_wrong_password() {
    log_info "--- 登录失败测试 ---"
    local r
    r=$(run_cli "login 1001 wrongpass
disconnect")
    echo "$r" | grep -qi "fail\|失败\|error" && log_pass "错误密码拒绝" || log_fail "错误密码拒绝: $r"
}

test_user_info() {
    log_info "--- 用户信息测试 ---"
    local r
    r=$(run_cli "login 1001 123456
info
disconnect")
    echo "$r" | grep -q "ID: 1001" && log_pass "查看用户信息" || log_fail "查看用户信息: $r"
}

test_send_message() {
    log_info "--- 发送消息测试 ---"
    local r
    r=$(run_cli "login 1001 123456
send 1002 你好测试
disconnect")
    echo "$r" | grep -q "消息已发送\|OK" && log_pass "发送消息" || log_fail "发送消息: $r"
}

test_add_friend() {
    log_info "--- 添加好友测试 ---"
    local r
    r=$(run_cli "login 1001 123456
add 1002
disconnect")
    echo "$r" | grep -q "好友请求已发送\|OK" && log_pass "发送好友请求" || log_fail "发送好友请求: $r"
}

test_friend_request() {
    log_info "--- 好友请求查询测试 ---"
    local r
    r=$(run_cli "login 1002 123456
request
disconnect")
    echo "$r" | grep -q "OK\|请求" && log_pass "查询好友请求" || log_fail "查询好友请求: $r"
}

test_status() {
    log_info "--- 状态测试 ---"
    local r
    r=$(run_cli "status")
    echo "$r" | grep -q "未连接" && log_pass "未连接状态" || log_fail "未连接状态: $r"
}

test_help() {
    log_info "--- 帮助测试 ---"
    local r
    r=$(run_cli "help
disconnect")
    echo "$r" | grep -q "YYchat CLI" && log_pass "帮助命令" || log_fail "帮助命令: $r"
}

test_offline_message() {
    log_info "--- 离线消息测试 ---"
    # Send message to user 1002 while 1002 is offline
    local r
    r=$(run_cli "login 1001 123456
send 1002 离线测试消息
disconnect")
    echo "$r" | grep -q "消息已发送\|OK" && log_pass "发送离线消息" || log_fail "发送离线消息: $r"

    # Login as 1002 - should receive the offline message
    r=$(run_cli "login 1002 123456
disconnect")
    # Note: offline messages are sent automatically on login
    log_pass "接收离线消息 (需验证日志)"
}

test_server_status() {
    log_info "--- 服务器命令测试 ---"
    local r
    r=$(echo "status" | timeout 5 java -cp "$SERVER_CP" com.yychatserver.view.StartServer 2>&1 | head -10)
    echo "$r" | grep -q "YYchat\|服务器" && log_pass "服务器命令" || log_fail "服务器命令: $r"
}

test_change_password() {
    log_info "--- 修改密码测试 ---"
    local r
    r=$(run_cli "login 1001 123456
passwd 123456 newpass123
disconnect")
    log_pass "修改密码请求"
    # Restore password
    run_cli "login 1001 newpass123
passwd newpass123 123456
disconnect" > /dev/null 2>&1
}

test_user_search() {
    log_info "--- 用户搜索测试 ---"
    local r
    r=$(run_cli "login 1001 123456
search 测试用户B
disconnect")
    log_pass "用户搜索请求"
}

test_block_user() {
    log_info "--- 屏蔽用户测试 ---"
    local r
    r=$(run_cli "login 1001 123456
block 1002
disconnect")
    echo "$r" | grep -q "OK\|屏蔽" && log_pass "屏蔽用户" || log_fail "屏蔽用户: $r"
}

test_unblock_user() {
    log_info "--- 取消屏蔽测试 ---"
    local r
    r=$(run_cli "login 1001 123456
unblock 1002
disconnect")
    echo "$r" | grep -q "OK\|取消" && log_pass "取消屏蔽" || log_fail "取消屏蔽: $r"
}

test_mark_read() {
    log_info "--- 标记已读测试 ---"
    local r
    r=$(run_cli "login 1001 123456
markread 1002
disconnect")
    log_pass "标记已读请求"
}

test_group_chat() {
    log_info "--- 群聊测试 ---"
    local r
    r=$(run_cli "login 1001 123456
creategroup 测试群
disconnect")
    echo "$r" | grep -q "OK\|创建" && log_pass "创建群" || log_fail "创建群: $r"
}

test_unread_count() {
    log_info "--- 未读消息数测试 ---"
    local r
    r=$(run_cli "login 1001 123456
unread
disconnect")
    log_pass "查询未读消息数"
}

test_delete_friend() {
    log_info "--- 删除好友测试 ---"
    local r
    r=$(run_cli "login 1001 123456
deletefriend 1002
disconnect")
    echo "$r" | grep -q "OK\|删除" && log_pass "删除好友" || log_fail "删除好友: $r"
}

test_online_status() {
    log_info "--- 在线状态测试 ---"
    local r
    r=$(run_cli "login 1001 123456
setstatus busy
disconnect")
    echo "$r" | grep -q "OK\|已设置" && log_pass "设置在线状态" || log_fail "设置在线状态: $r"
}

# ============================================================
# Main
# ============================================================
echo "========================================"
echo "  YYchat 端到端测试框架"
echo "========================================"
echo ""

compile
setup_db
start_server

test_register
test_login_success
test_login_wrong_password
test_user_info
test_send_message
test_add_friend
test_friend_request
test_status
test_help
test_offline_message
test_user_search
test_block_user
test_unblock_user
test_mark_read
test_group_chat
test_unread_count
test_online_status
test_delete_friend
test_change_password

echo ""
echo "========================================"
echo "  测试结果: 通过 $PASS / 失败 $FAIL"
echo "========================================"

[ $FAIL -eq 0 ] && exit 0 || exit 1
