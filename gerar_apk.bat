@echo off
chcp 65001 >nul
echo Compilando APK de debug...
if exist "gradlew.bat" (
    call gradlew.bat assembleDebug
) else (
    call gradle assembleDebug
)

if %errorlevel% neq 0 (
    echo Falha ao compilar o APK. Verifique se o Android SDK e o JDK estao configurados.
    pause
    exit /b 1
)

echo.
echo APK gerado em: app\build\outputs\apk\debug\app-debug.apk
pause
