@echo off
echo Running comprehensive survival assistant tests...
echo.

if not exist bin (
    echo Building project first...
    call build.cmd
    echo.
)

echo Starting tests...
echo ================================================== > test_results.txt
echo SURVIVAL ASSISTANT TEST RESULTS >> test_results.txt
echo %DATE% %TIME% >> test_results.txt
echo ================================================== >> test_results.txt
echo. >> test_results.txt

for /f "tokens=*" %%i in (comprehensive_test_inputs.txt) do (
    echo Testing: %%i
    echo Testing: %%i >> test_results.txt
    powershell -NoProfile -Command "'%%i' | java -cp 'bin;lib\\json.jar' Main" >> test_results.txt 2>&1
    echo. >> test_results.txt
    echo.
)

echo Tests completed. Results saved to test_results.txt
echo.
echo To view results: type test_results.txt