@REM Maven Wrapper for Windows
@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar

if not exist "%WRAPPER_JAR%" (
  echo Error: maven-wrapper.jar not found
  echo Run: mvn -N wrapper:wrapper
  exit /b 1
)

java -jar "%WRAPPER_JAR%" %*
