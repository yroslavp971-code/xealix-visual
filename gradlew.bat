@rem Gradle startup script for Windows
@echo off
gradle %*
set ERROR_CODE=%ERRORLEVEL%
exit /b %ERRORCODE%
