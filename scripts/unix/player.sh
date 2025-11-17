#!/bin/bash
set -u
set -e

# Switch to the directory of the current file
dirname "$0" >/dev/null
cd "$( dirname "$0" )"

echo -ne "\033]0;Player\007"
java -jar player-1.0.0.jar
