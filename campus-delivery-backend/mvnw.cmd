@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script for Windows
@REM ----------------------------------------------------------------------------
@setlocal

set ERROR_CODE=0

@REM Find project base dir (where pom.xml is)
set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set MAVEN_WRAPPER_PROPERTIES="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

@REM Try to download maven-wrapper.jar if not present
@if exist %MAVEN_WRAPPER_JAR% (
    @echo Found %MAVEN_WRAPPER_JAR%
) else (
    @echo Couldn't find %MAVEN_WRAPPER_JAR%, downloading it ...
    powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar -OutFile '%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar'}"
)

@REM Set JAVA_HOME if not set
@if not "%JAVA_HOME%"=="" goto foundJavaHome
@echo JAVA_HOME is not set, using java from PATH
set JAVA_EXE=java.exe
goto execute

:foundJavaHome
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"

:execute
@REM Read Maven version from properties
@REM Extract distributionUrl from properties file
for /f "tokens=2 delims==" %%a in ('findstr "distributionUrl" %MAVEN_WRAPPER_PROPERTIES%') do set DISTRIBUTION_URL=%%a

@REM Run maven wrapper
"%JAVA_EXE%" ^
  -jar %MAVEN_WRAPPER_JAR% ^
  -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% ^
  org.apache.maven.wrapper.MavenWrapperMain %*

if ERRORLEVEL 1 set ERROR_CODE=1

endlocal & set ERROR_CODE=%ERROR_CODE%
exit /B %ERROR_CODE%
