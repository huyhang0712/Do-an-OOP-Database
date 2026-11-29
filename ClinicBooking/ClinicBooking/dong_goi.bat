@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title ClinicBooking - Dong goi

rem ============================================================
rem  Tao lai lib\ClinicBooking.jar tu ma nguon (can JDK 11 tro len, KHONG can Maven).
rem  Chay file nay moi khi ban sua ma nguon, roi chay chay.bat.
rem ============================================================

set "JAVAC_EXE="
set "JAR_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
  set "JAVAC_EXE=%JAVA_HOME%\bin\javac.exe"
  set "JAR_EXE=%JAVA_HOME%\bin\jar.exe"
)
if not defined JAVAC_EXE (
  where javac >nul 2>nul
  if not errorlevel 1 (
    set "JAVAC_EXE=javac"
    set "JAR_EXE=jar"
  )
)
if not defined JAVAC_EXE (
  for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%D\bin\javac.exe" (
    set "JAVAC_EXE=%%D\bin\javac.exe"
    set "JAR_EXE=%%D\bin\jar.exe"
  )
)
if not defined JAVAC_EXE (
  echo [LOI] Khong tim thay JDK ^(javac^). Hay cai JDK 11 tro len.
  pause
  exit /b 1
)

if exist build rmdir /s /q build
mkdir build\classes
if not exist lib mkdir lib

echo Dang bien dich...
"%JAVAC_EXE%" -encoding UTF-8 --release 11 -sourcepath src\main\java -d build\classes src\main\java\com\clinic\Main.java src\main\java\com\clinic\DungChung\tools\HashPasswordTool.java
if errorlevel 1 (
  echo [LOI] Bien dich that bai. Xem thong bao phia tren.
  pause
  exit /b 1
)

echo Dang chep tai nguyen va script SQL...
xcopy /E /I /Y /Q src\main\resources build\classes >nul
xcopy /E /I /Y /Q sql build\classes\sql >nul

echo Dang tao lib\ClinicBooking.jar...
"%JAR_EXE%" cfe lib\ClinicBooking.jar com.clinic.Main -C build\classes .
if errorlevel 1 (
  echo [LOI] Khong tao duoc file jar.
  pause
  exit /b 1
)
rmdir /s /q build
echo Xong. Chay chay.bat de mo ung dung.
pause
endlocal
