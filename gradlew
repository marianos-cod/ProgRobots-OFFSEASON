#!/bin/sh
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$WRAPPER" ]; then
  echo 'Obtendo Gradle Wrapper oficial WPILib 2026.2.1...'
  curl -fL 'https://raw.githubusercontent.com/gradle/gradle/v8.11.0/gradle/wrapper/gradle-wrapper.jar' -o "$WRAPPER.tmp"
  mv "$WRAPPER.tmp" "$WRAPPER"
fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; elif [ -x "$HOME/wpilib/2026/jdk/bin/java" ]; then JAVA="$HOME/wpilib/2026/jdk/bin/java"; fi
exec "$JAVA" -classpath "$WRAPPER" org.gradle.wrapper.GradleWrapperMain "$@"
