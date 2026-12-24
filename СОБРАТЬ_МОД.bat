@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
echo ==========================================
echo          BLOCKS VISUALS - BUILD
echo ==========================================
where java >nul 2>nul
if errorlevel 1 (
  echo ОШИБКА: Java не найдена. Установи Java 21.
  pause
  exit /b 1
)
java -version
set "GVER=9.2.1"
set "GDIR=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GVER%-bin\manual"
set "GEXE=%GDIR%\gradle-%GVER%\bin\gradle.bat"
if not exist "%GEXE%" (
  echo.
  echo Первый запуск: скачиваю Gradle %GVER%...
  if not exist "%GDIR%" mkdir "%GDIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GVER%-bin.zip' -OutFile '%GDIR%\gradle.zip'"
  if errorlevel 1 (
    echo Не удалось скачать Gradle. Проверь интернет и повтори запуск.
    pause
    exit /b 1
  )
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GDIR%\gradle.zip' -DestinationPath '%GDIR%' -Force"
  if errorlevel 1 (
    echo Не удалось распаковать Gradle.
    pause
    exit /b 1
  )
)
echo.
echo Собираю мод...
call "%GEXE%" --no-daemon clean build
if errorlevel 1 (
  echo.
  echo СБОРКА НЕ УДАЛАСЬ. Скопируй сюда весь текст ошибки.
  pause
  exit /b 1
)
echo.
echo ГОТОВО! Файл находится в папке build\libs
explorer "%CD%\build\libs"
pause
