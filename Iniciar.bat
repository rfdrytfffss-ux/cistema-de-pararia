@echo off
chcp 65001 >nul
echo ========================================
echo   Supermercado Pro - Sistema de Gestao
echo ========================================
echo.
echo Iniciando o sistema...
echo.
"oracleJdk-26\bin\java.exe" -cp bin SupermarketProApp
echo.
echo Sistema finalizado.
pause
