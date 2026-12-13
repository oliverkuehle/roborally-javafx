#!/bin/sh
# Build and start a part of the game: ./run.sh server | client | ai
set -e
cd "$(dirname "$0")"

case "$1" in
  server) MAIN=de.lmu.sep.sephphh.server.Main ;;
  client) MAIN=de.lmu.sep.sephphh.client.Main ;;
  ai)     MAIN=de.lmu.sep.sephphh.client.MainAI ;;
  *) echo "Usage: ./run.sh server | client | ai"; exit 1 ;;
esac

mvn -q -DskipTests compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
exec java --enable-native-access=ALL-UNNAMED -cp "target/classes:$(cat target/classpath.txt)" "$MAIN"
