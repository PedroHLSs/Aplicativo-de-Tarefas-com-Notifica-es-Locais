#!/bin/sh
# Gradle start up script for POSIX. Para gerar o gradle-wrapper.jar,
# abra o projeto no Android Studio (ele cria automaticamente) ou rode:
#   gradle wrapper
APP_HOME=$(cd "$(dirname "$0")" && pwd)
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
exec java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
