@echo off
setlocal
set GRADLE_VERSION=9.2.1
if not defined GRADLE_USER_HOME set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set GRADLE_HOME=%GRADLE_USER_HOME%\voidmenu-bootstrap\gradle-%GRADLE_VERSION%
set GRADLE_ZIP=%GRADLE_USER_HOME%\voidmenu-bootstrap\gradle-%GRADLE_VERSION%-bin.zip
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%GRADLE_USER_HOME%\voidmenu-bootstrap" mkdir "%GRADLE_USER_HOME%\voidmenu-bootstrap"
  if not exist "%GRADLE_ZIP%" (
    echo Downloading Gradle %GRADLE_VERSION% (one-time setup)...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%GRADLE_ZIP%'"
    if errorlevel 1 exit /b 1
  )
  echo Installing Gradle...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Force '%GRADLE_ZIP%' '%GRADLE_USER_HOME%\voidmenu-bootstrap'"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_HOME%\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
