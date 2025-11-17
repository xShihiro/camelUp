#!/bin/bash
set -u
set -e

# Switch to the directory of the current file
dirname "$0" >/dev/null
cd "$( dirname "$0" )"

echo -ne "\033]0;Observer\007"
java -jar observer-1.0.0.jar
