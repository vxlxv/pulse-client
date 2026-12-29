@echo off
rem Build helper for sandboxed agents, whose user profile differs from the developer's.
rem Usage: agent-build.cmd compileJava   or   agent-build.cmd test
set "DEV_HOME=C:\Users\server"
set "GRADLE_USER_HOME=%DEV_HOME%\.gradle"
for /d %%d in ("%DEV_HOME%\.jdks\jdk-21*") do set "JAVA_HOME=%%d"
for /d %%d in ("%DEV_HOME%\.jdks\jdk8*") do set "JDK8=%%d"
call "%~dp0gradlew.bat" %* --offline --no-daemon --console=plain "-Porg.gradle.java.installations.paths=%JDK8%"
exit /b %ERRORLEVEL%
