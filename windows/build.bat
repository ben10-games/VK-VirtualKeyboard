@echo off
REM build.bat -- packages VK Companion into a standalone .exe
REM Run this from D:\VK2\windows after "pip install -r requirements.txt"

echo Building VK Companion.exe ...

pyinstaller --onefile --windowed --name "VK Companion" vk_companion.py

echo.
echo Done. Your exe is at: dist\VK Companion.exe
echo You can copy that single file anywhere -- it does not need Python installed.
pause
