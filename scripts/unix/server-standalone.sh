#!/bin/bash
set -u
set -e

# Switch to the directory of the current file
dirname "$0" >/dev/null
cd "$( dirname "$0" )"

echo -ne "\033]0;Server\007"
java -jar server-1.0.0.jar --auto-admin 6
