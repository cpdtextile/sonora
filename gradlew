#!/bin/sh
# Minimal Gradle Wrapper launcher script.
# Run `gradle wrapper` locally if gradle-wrapper.jar is not yet generated.
APP_HOME="$(cd "$(dirname "$0")" && pwd -P)"
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$CLASSPATH" ]; then
    echo "gradle-wrapper.jar not found. Falling back to system 'gradle' if available..."
    exec gradle "$@"
fi
exec java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
