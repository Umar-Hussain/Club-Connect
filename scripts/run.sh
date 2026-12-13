#!/usr/bin/env bash
# Compile and run Club Connect from the command line.
# Requires JDK 17+ and the MySQL Connector/J jar (set MYSQL_JAR or place it in lib/).
set -euo pipefail
cd "$(dirname "$0")/.."

MYSQL_JAR="${MYSQL_JAR:-$(ls lib/mysql-connector-j-*.jar 2>/dev/null | head -1 || true)}"
if [ -z "$MYSQL_JAR" ]; then
  echo "MySQL Connector/J not found. Download it into lib/ or set MYSQL_JAR=/path/to/jar" >&2
  exit 1
fi

rm -rf out && mkdir -p out
javac -d out $(find src -name '*.java')
java -cp "out:$MYSQL_JAR" view.ClubConnectApp
