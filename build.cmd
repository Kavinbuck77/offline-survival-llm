@echo off
setlocal
if not exist bin mkdir bin
pushd "%~dp0"

dir /b /s src\*.java > sources.txt
javac -cp "lib\json.jar" -d bin @sources.txt
if exist sources.txt del sources.txt
popd
endlocal
