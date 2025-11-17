@echo off
setlocal enabledelayedexpansion

set ENGINES_COUNT=6
set IP=localhost
set PORT=62263

set engineNames[1]="Voldemort"
set engineNames[2]="Gandalf"
set engineNames[3]="Darth Vader"
set engineNames[4]="GommeHD"
set engineNames[5]="Gollum"
set engineNames[6]="Peter Lustig"


for /l %%i in (1,1,%ENGINES_COUNT%) do (
    echo Starte Engine [Bot %%i] mit Name "!engineNames[%%i]!"
    start cmd /k "title [Bot %%i] & java -jar engine-1.0.0.jar %IP% %PORT% !engineNames[%%i]!
)

exit
