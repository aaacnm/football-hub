@echo off
echo ========================================
echo 足球比赛报名系统 - 数据库表创建工具
echo ========================================
echo.
echo 这个脚本将帮助你在MySQL中创建f_match表
echo.

set /p db_host="请输入MySQL主机地址 (默认localhost): "
if "%db_host%"=="" set db_host=localhost

set /p db_port="请输入MySQL端口 (默认3306): "
if "%db_port%"=="" set db_port=3306

set /p db_user="请输入MySQL用户名 (默认root): "
if "%db_user%"=="" set db_user=root

set /p db_name="请输入数据库名称: "
if "%db_name%"=="" (
    echo 数据库名称不能为空！
    pause
    exit /b 1
)

echo.
echo 正在连接MySQL服务器...
echo 主机: %db_host%:%db_port%
echo 用户: %db_user%
echo 数据库: %db_name%
echo.

echo 请手动复制以下SQL语句到MySQL客户端中执行:
echo ========================================
echo CREATE TABLE IF NOT EXISTS f_match (
echo   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '比赛ID',
echo   name VARCHAR(200) NOT NULL COMMENT '比赛名称',
echo   description TEXT COMMENT '比赛描述',
echo   location VARCHAR(200) COMMENT '比赛地点',
echo   match_time TIMESTAMP NULL COMMENT '比赛时间',
echo   registration_deadline TIMESTAMP NULL COMMENT '报名截止时间',
echo   status INT DEFAULT 0 COMMENT '比赛状态(0:报名中,1:报名截止,2:进行中,3:已结束,4:已取消)',
echo   max_teams INT DEFAULT 10 COMMENT '最大报名队伍数',
echo   create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
echo   update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
echo ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛表';
echo ========================================
echo.
echo 或者你可以使用以下命令:
echo mysql -h %db_host% -P %db_port% -u %db_user% -p %db_name% < "D:\code\football\back\football\create-database-tables.sql"
echo.
echo 执行完成后，请重启后端应用程序。
echo.

set /p continue="按任意键继续..."
pause