@echo off
echo ========================================
echo  CampusConnect - Starting All Services
echo ========================================
echo.

REM Start Spring Backend in a new window
echo Starting Spring Backend on Port 8081...
start "Spring Backend" cmd /k "cd /d %~dp0backend-spring && mvn spring-boot:run -Dspring.profiles.active=local"

REM Wait a few seconds for backend to initialize
echo Waiting for backend to initialize...
timeout /t 5 /nobreak > nul

REM Start Frontend in a new window
echo Starting Frontend on Port 3000...
start "Frontend" cmd /k "cd /d %~dp0frontend && npm start"

echo.
echo ========================================
echo  Both services are starting!
echo  - Backend: http://localhost:8081
echo  - Frontend: http://localhost:3000
echo  - Swagger UI: http://localhost:8081/swagger-ui.html
echo ========================================
echo.
echo Press any key to close this window...
pause > nul
