#!/usr/bin/env bash
set -e
# Requires JDK 8 and Gradle 4.9 on PATH.
gradle build
echo "Built JAR is in build/libs/"
