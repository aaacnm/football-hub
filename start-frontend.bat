@echo off
echo 正在启动足球比赛报名系统前端...

REM 进入前端目录
cd front\football

REM 检查是否已安装依赖
if not exist node_modules (
    echo 正在安装依赖...
    call npm install
    if %ERRORLEVEL% neq 0 (
        echo 依赖安装失败！
        pause
        exit /b 1
    )
)

REM 启动开发服务器
echo 正在启动前端开发服务器...
call npm run dev

pause