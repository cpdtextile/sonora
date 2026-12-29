@echo off
setlocal
set APP_HOME=%~dp0
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
if not exist "%CLASSPATH%" (
    echo gradle-wrapper.jar not found. Falling back to system gradle...
    gradle %*
    exit /b %ERRORLEVEL%
)
java -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
