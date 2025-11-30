@ECHO OFF
SETLOCAL ENABLEDELAYEDEXPANSION

SET "BASEDIR=%~dp0"
IF "!BASEDIR!"=="" SET "BASEDIR=."

SET "WRAPPER_JAR=!BASEDIR!.mvn\wrapper\maven-wrapper.jar"
SET "WRAPPER_PROPERTIES=!BASEDIR!.mvn\wrapper\maven-wrapper.properties"

IF NOT EXIST "!WRAPPER_JAR!" (
    IF NOT EXIST "!WRAPPER_PROPERTIES!" (
        ECHO ERROR: Wrapper properties file not found at "!WRAPPER_PROPERTIES!".
        EXIT /B 1
    )

    FOR /F "usebackq tokens=1,2 delims==" %%A IN ("!WRAPPER_PROPERTIES!") DO (
        IF "%%A"=="wrapperUrl" SET "WRAPPER_URL=%%B"
    )

    IF NOT DEFINED WRAPPER_URL SET "WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

    ECHO Downloading Maven wrapper jar from !WRAPPER_URL!
    POWERSHELL -NoProfile -Command "Invoke-WebRequest -UseBasicParsing -Uri '!WRAPPER_URL!' -OutFile '!WRAPPER_JAR!'"

    IF ERRORLEVEL 1 (
        ECHO ERROR: Failed to download Maven wrapper jar.
        EXIT /B 1
    )
)

SET "MAVEN_PROJECTBASEDIR=!BASEDIR!"
IF "!MAVEN_PROJECTBASEDIR:~-1!"=="\" SET "MAVEN_PROJECTBASEDIR=!MAVEN_PROJECTBASEDIR:~0,-1!"
FOR %%I IN ("!MAVEN_PROJECTBASEDIR!") DO SET "MAVEN_PROJECTBASEDIR=%%~fI"

SET "JAVA_EXE=java"
IF DEFINED JAVA_HOME SET "JAVA_EXE=%JAVA_HOME%\bin\java.exe"

"%JAVA_EXE%" -classpath "!WRAPPER_JAR!" "-Dmaven.multiModuleProjectDirectory=!MAVEN_PROJECTBASEDIR!" org.apache.maven.wrapper.MavenWrapperMain %*
SET "ERROR_CODE=%ERRORLEVEL%"

ENDLOCAL & EXIT /B %ERROR_CODE%
