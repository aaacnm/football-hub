@echo off
echo 正在测试编译...

cd /d "%~dp0"

echo 检查Java版本...
java -version

echo 清理并编译项目...
call mvn clean compile -q

if %ERRORLEVEL% EQU 0 (
    echo ✅ 编译成功！
    echo.
    echo 启动应用程序...
    call mvn spring-boot:run
) else (
    echo ❌ 编译失败！
    echo 请检查上面的错误信息。
)

pause