@echo off
echo 正在启动足球比赛报名系统后端...

REM 进入后端目录
cd back\football

REM 清理并编译项目
echo 正在编译项目...
call mvn clean compile

REM 检查编译是否成功
if %ERRORLEVEL% neq 0 (
    echo 编译失败，请检查错误信息！
    pause
    exit /b 1
)

echo 编译成功！

REM 启动应用 (使用正确的启动类)
echo 正在启动Spring Boot应用...
echo 主类: com.pjh.springboot.FootballApplication
call mvn spring-boot:run -Dspring-boot.run.main-class=com.pjh.springboot.FootballApplication

pause