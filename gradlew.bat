@echo off
setlocal
set "APP_HOME=%~dp0"
set "WRAPPER=%APP_HOME%gradle\wrapper\gradle-wrapper.jar"
if not exist "%WRAPPER%" (
  echo Obtendo Gradle Wrapper oficial WPILib 2026.2.1...
  powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.11.0/gradle/wrapper/gradle-wrapper.jar' -OutFile ($env:WRAPPER + '.tmp'); Move-Item -Force ($env:WRAPPER + '.tmp') $env:WRAPPER"
  if errorlevel 1 exit /b 1
)
set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_HOME if exist "%PUBLIC%\wpilib\2026\jdk\bin\java.exe" set "JAVA_EXE=%PUBLIC%\wpilib\2026\jdk\bin\java.exe"
"%JAVA_EXE%" -classpath "%WRAPPER%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
