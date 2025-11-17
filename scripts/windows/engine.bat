@echo off
setlocal enabledelayedexpansion

set ENGINES_COUNT=1
set IP=localhost
set PORT=62263

set engineNames[1]="swtpra6"

for /l %%i in (1,1,%ENGINES_COUNT%) do (
    echo Starte Engine [Bot %%i] mit Name "!engineNames[%%i]!"
    start cmd /k "title [Bot %%i] & java -jar engine-1.0.0.jar %IP% %PORT% !engineNames[%%i]!
)

exit
