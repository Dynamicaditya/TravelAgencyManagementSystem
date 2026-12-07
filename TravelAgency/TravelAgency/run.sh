#!/bin/bash
# Starts the Travel Agency web server. Run ./compile.sh first.
if ! ls lib/mysql-connector*.jar >/dev/null 2>&1; then
    echo "ERROR: MySQL Connector jar not found in the lib folder."
    echo "Download it and place it in lib/  - see README.md, Step 3."
    exit 1
fi
java -cp "out:lib/*" Main
