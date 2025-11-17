#!/bin/bash
ENGINES_COUNT=6
IP=localhost
PORT=62263

# exit script, if a command fails
set -e

# If an undefined variable is used, exit with error
set -u

# Switch to the directory of the current file
dirname "$0" >/dev/null
cd "$( dirname "$0" )"

engineNames=("Voldemort" "Gandalf" "Darth Vader" "GommeHD" "Gollum" "Peter Lustig")

for ((i=0; i<ENGINES_COUNT; i++)); do
    echo "Starting Engine number $i ${engineNames[$i]}"
    bash -c "echo -ne '\033]0;[Bot ${i}]\007'; java -jar engine-1.0.0.jar '${IP}' '${PORT}' '${engineNames[$i]}'" &
done
