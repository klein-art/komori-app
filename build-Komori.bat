@echo off
setlocal
if "%JAVA_HOME%"=="" (
  echo Please set JAVA_HOME to a JDK 21 installation.
  exit /b 1
)
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo JAVA_HOME does not point to a valid JDK.
  exit /b 1
)
if "%ANDROID_HOME%"=="" if not "%ANDROID_SDK_ROOT%"=="" set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
if "%ANDROID_HOME%"=="" (
  echo Please set ANDROID_HOME to your Android SDK folder.
  exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
call gradlew.bat --no-configuration-cache :app:assembleRelease
if errorlevel 1 (
  echo Build failed. Check the Android SDK and JDK 21 setup.
  exit /b 1
)
copy /Y app\build\outputs\apk\release\app-arm64-v8a-release.apk Komori.apk >nul
if errorlevel 1 (
    echo APKs were built, but Komori.apk could not be updated.
    exit /b 1
)
echo Optimized APKs created at app\build\outputs\apk\release\
echo Choose the APK matching the device architecture. Most Android phones use arm64-v8a.
echo Komori.apk is the arm64-v8a package.
endlocal
