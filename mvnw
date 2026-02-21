#!/bin/sh
# Maven Wrapper - run Maven without requiring a global Maven install
# Usage: ./mvnw <maven-args>

set -e

MAVEN_PROJECTBASEDIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_LAUNCHER="org.apache.maven.wrapper.MavenWrapperMain"

if [ ! -f "$WRAPPER_JAR" ]; then
  echo "Error: maven-wrapper.jar not found at $WRAPPER_JAR"
  echo "Run: mvn -N wrapper:wrapper"
  exit 1
fi

exec java -jar "$WRAPPER_JAR" "$@"
