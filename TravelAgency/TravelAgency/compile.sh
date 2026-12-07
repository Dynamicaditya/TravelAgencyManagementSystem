#!/bin/bash
# Compiles all Java files from the src folder into the out folder.
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
if [ $? -ne 0 ]; then
    echo
    echo "COMPILATION FAILED. Read the error messages above."
    exit 1
fi
echo "Compilation successful. Now run ./run.sh"
