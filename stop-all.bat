@echo off
echo Stopping all CampusConnect services...

REM Kill Java processes (Spring Boot)
taskkill /F /IM java.exe /T 2>nul
echo Stopped backend services.

REM Kill Node processes (Frontend)
taskkill /F /IM node.exe /T 2>nul
echo Stopped frontend services.

echo.
echo All services stopped.
pause
