#!/usr/bin/env sh
DEFAULT_JVM_OPTS="-Xmx64m -Xms64m"
APP_HOME=$(pwd)
exec gradle "$@"
