#!/usr/bin/env bash
# Runs the suite WITHOUT Maven (only needed where Maven Central is unreachable).
# Put selenium-server-<ver>.jar, testng and its dependency jars in ./libs (or set LIBS_DIR), then:
#   scripts/run-without-maven.sh [suite.xml] [extra -Dkey=value options...]
# The normal way to run the project is:  mvn clean test
set -euo pipefail
cd "$(dirname "$0")/.."
LIBS_DIR="${LIBS_DIR:-libs}"
SUITE="${1:-testng.xml}"; shift || true
rm -rf target/test-classes && mkdir -p target/test-classes
javac -d target/test-classes -cp "$LIBS_DIR/*" $(find src/test/java -name '*.java')
cp -r src/test/resources/. target/test-classes/
java "$@" -cp "target/test-classes:$LIBS_DIR/*" org.testng.TestNG ${TESTNG_OPTS:-} -d target/testng-output "$SUITE"
