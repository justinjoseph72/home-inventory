#!/usr/bin/env sh

JVM_DEFAULT_FLAGS='-XX:MaxRAMPercentage=25.0'
# picks the additional params from the environment variables is set else empty
ADDITIONAL_JVM_FLAGS=${ADDITIONAL_JVM_FLAGS:-}

exec java ${JVM_DEFAULT_FLAGS} ${ADDITIONAL_JVM_FLAGS} -jar app.jar