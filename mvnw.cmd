@echo off
setlocal enabledelayedexpansion

set "MAVEN_PROJECTBASEDIR=%~dp0"
set "EXEC_DIR=%cd%"
set "WDIR=%EXEC_DIR%"

:findBaseDir
if exist "%WDIR%\.mvn" goto baseDirFound
cd ..
if "%WDIR%"=="%cd%" goto baseDirNotFound
set "WDIR=%cd%"
goto findBaseDir

:baseDirFound
set "MAVEN_PROJECTBASEDIR=%WDIR%"
cd "%EXEC_DIR%"
goto endDetectBaseDir

:baseDirNotFound
set "MAVEN_PROJECTBASEDIR=%EXEC_DIR%"
cd "%EXEC_DIR%"

:endDetectBaseDir

set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain"
set "DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.2.0/maven-wrapper-distribution-3.2.0-bin.zip"

for /f "usebackq tokens=1,2 delims==" %%A in ("%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties") do (
    if "%%A"=="wrapperUrl" set "DOWNLOAD_URL=%%B"
)

if not exist "%WRAPPER_JAR%" (
    echo Downloading Maven wrapper...
    powershell -ExecutionPolicy Bypass -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $wc = New-Object System.Net.WebClient; $wc.DownloadFile('%DOWNLOAD_URL%', '%WRAPPER_JAR%.tmp'); Expand-Archive '%WRAPPER_JAR%.tmp' -DestinationPath '%MAVEN_PROJECTBASEDIR%\.mvn\wrapper'; Remove-Item '%WRAPPER_JAR%.tmp'}"
)

set "MAVEN_JAVA_EXE=%JAVA_HOME%\bin\java.exe"

if not exist "%MAVEN_JAVA_EXE%" (
    echo ERROR: JAVA_HOME is not set or invalid.
    echo Please set JAVA_HOME to your JDK installation directory.
    pause
    exit /b 1
)

"%MAVEN_JAVA_EXE%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
