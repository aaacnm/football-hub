@echo off
echo 正在安装足球比赛报名系统前端依赖...

REM 进入前端目录
cd front\football

REM 显示当前目录
echo 当前目录: %CD%

REM 检查npm是否可用
echo 检查npm版本...
npm --version

REM 清理缓存
echo 正在清理npm缓存...
call npm cache clean --force

REM 安装依赖
echo 正在安装依赖包...
call npm install

REM 检查安装结果
if %ERRORLEVEL% neq 0 (
    echo ❌ 依赖安装失败！
    echo 请检查：
    echo 1. 网络连接是否正常
    echo 2. npm源是否可用
    echo 3. 尝试使用淘宝源：npm config set registry https://registry.npmmirror.com
    pause
    exit /b 1
)

echo ✅ 依赖安装成功！

REM 显示安装的包
echo 已安装的依赖包：
npm list --depth=0

REM 启动开发服务器
echo 正在启动开发服务器...
call npm run dev

pause