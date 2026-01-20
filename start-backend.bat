@echo off
echo Starting Spring Backend Server on Port 8081...
cd backend-spring
call mvn spring-boot:run -Dspring.profiles.active=local
pause
