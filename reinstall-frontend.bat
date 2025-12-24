@echo off
echo 正在重新安装前端依赖...

REM 进入前端目录
cd front\football

REM 删除现有的node_modules和package-lock.json
if exist node_modules (
    echo 正在删除旧的依赖...
    rmdir /s /q node_modules
)

if exist package-lock.json (
    echo 正在删除package-lock.json...
    del package-lock.json
)

REM 重新安装依赖
echo 正在重新安装npm依赖...
call npm install

REM 检查安装是否成功
if %ERRORLEVEL% neq 0 (
    echo 依赖安装失败！
    pause
    exit /b 1
)

echo 依赖安装成功！

REM 启动开发服务器
echo 正在启动前端开发服务器...
call npm run dev

pause