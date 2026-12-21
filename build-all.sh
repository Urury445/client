#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
command -v java >/dev/null || { echo "Java 25 is required." >&2; exit 1; }
command -v gradle >/dev/null || { echo "Gradle 9.9.4+ is required (no wrapper binary is bundled)." >&2; exit 1; }
JAVA_MAJOR="$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/{print $2; exit}')"
if [[ "${JAVA_MAJOR}" != "25" ]]; then echo "Expected JDK 25; found Java ${JAVA_MAJOR:-unknown}." >&2; exit 1; fi
gradle --version | head -n 12
(cd "$ROOT/client" && gradle clean build)
(cd "$ROOT/server" && gradle clean build)
echo "Client JAR: $ROOT/client/build/libs/"
echo "Server JAR: $ROOT/server/build/libs/"
