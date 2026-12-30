@echo off
setlocal
pushd "%~dp0"

set "CMD=%~1"
if "%CMD%"=="" goto help
if /i "%CMD%"=="help" goto help
if /i "%CMD%"=="-h" goto help
if /i "%CMD%"=="--help" goto help

set "TASK="
if /i "%CMD%"=="demo" set "TASK=runUiDemo"
if /i "%CMD%"=="server" set "TASK=bootRun"
if /i "%CMD%"=="ui" set "TASK=runUi"
if /i "%CMD%"=="test" set "TASK=test"

if "%TASK%"=="" (
    echo Unknown command: %CMD% 1>&2
    call :print_usage 1>&2
    popd
    exit /b 1
)

shift
set "ARGS="
:collect_args
if "%~1"=="" goto run
set "ARGS=%ARGS% %1"
shift
goto collect_args

:run
call "%~dp0gradlew.bat" %TASK%%ARGS%
set "EXIT_CODE=%ERRORLEVEL%"
popd
exit /b %EXIT_CODE%

:help
call :print_usage
popd
exit /b 0

:print_usage
echo Usage: grad.bat ^<command^> [args...]
echo.
echo Commands:
echo   demo     Run Swing component demo (no database) [runUiDemo]
echo   server   Run Spring Boot server [bootRun]
echo   ui       Run Spring + Swing desktop app [runUi]
echo   test     Run tests [test]
echo   help     Show this help
exit /b 0
