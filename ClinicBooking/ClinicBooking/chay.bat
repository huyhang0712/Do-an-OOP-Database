@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title ClinicBooking

rem ============================================================
rem  CHAY CLINICBOOKING (khong can IntelliJ, khong can Maven)
rem  Chi can: Java (JDK 11 tro len) va SQL Server dang chay.
rem ============================================================

rem --- 1. Tim Java ---
set "JAVA_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE (
  where java >nul 2>nul
  if not errorlevel 1 set "JAVA_EXE=java"
)
if not defined JAVA_EXE (
  for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%D\bin\java.exe" set "JAVA_EXE=%%D\bin\java.exe"
)
if not defined JAVA_EXE (
  echo [LOI] Khong tim thay Java. Hay cai JDK 11 tro len roi chay lai.
  pause
  exit /b 1
)

rem --- 2. Kiem tra file ung dung va thu vien SQL Server ---
if not exist "lib\ClinicBooking.jar" (
  echo [LOI] Thieu lib\ClinicBooking.jar. Hay chay dong_goi.bat de tao file nay.
  pause
  exit /b 1
)
if not exist "lib\mssql-jdbc-12.8.1.jre11.jar" (
  echo Dang tai thu vien SQL Server, chi lan dau, can Internet...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; try { Invoke-WebRequest -UseBasicParsing -Uri 'https://github.com/microsoft/mssql-jdbc/releases/download/v12.8.1/mssql-jdbc-12.8.1.jre11.jar' -OutFile 'lib\mssql-jdbc-12.8.1.jre11.jar' } catch { exit 1 }"
  if errorlevel 1 (
    if exist "lib\mssql-jdbc-12.8.1.jre11.jar" del "lib\mssql-jdbc-12.8.1.jre11.jar"
    echo [LOI] Khong tai duoc thu vien. Hay tai tay file mssql-jdbc-12.8.1.jre11.jar tu
    echo        https://github.com/microsoft/mssql-jdbc/releases/tag/v12.8.1
    echo        roi chep vao thu muc lib.
    pause
    exit /b 1
  )
)

rem --- 3. File DLL cho Windows Authentication (tai tu trang chinh thuc cua Microsoft o lan dau) ---
if not exist "lib\auth\mssql-jdbc_auth-12.8.1.x64.dll" (
  echo Dang tai file DLL cho Windows Authentication, chi lan dau, can Internet...
  if not exist "lib\auth" mkdir "lib\auth"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; try { Invoke-WebRequest -UseBasicParsing -Uri 'https://github.com/microsoft/mssql-jdbc/releases/download/v12.8.1/mssql-jdbc_auth.zip' -OutFile 'lib\auth\auth.zip'; Expand-Archive -Force -Path 'lib\auth\auth.zip' -DestinationPath 'lib\auth\tmp'; Copy-Item 'lib\auth\tmp\x64\*.dll' 'lib\auth\' -Force; Copy-Item 'lib\auth\tmp\x86\*.dll' 'lib\auth\' -Force; Remove-Item 'lib\auth\tmp' -Recurse -Force; Remove-Item 'lib\auth\auth.zip' -Force } catch { exit 1 }"
  if errorlevel 1 (
    echo [CANH BAO] Khong tai duoc file DLL. Dang nhap Windows Authentication se khong dung duoc.
    echo            Ban van dung duoc kieu SQL Server Authentication trong hop thoai Cau hinh ket noi.
  )
)

rem --- 4. Chay ung dung ---
"%JAVA_EXE%" -Dfile.encoding=UTF-8 -Djava.library.path="%~dp0lib\auth" -cp "lib\*" com.clinic.Main
if errorlevel 1 (
  echo.
  echo Ung dung ket thuc voi loi. Xem thong bao phia tren.
  pause
)
endlocal
