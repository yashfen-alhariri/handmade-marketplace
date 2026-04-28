#!/bin/bash
JUNIT_JAR=$(find lib -name "junit*.jar" | head -n 1)
HAMCREST_JAR=$(find lib -name "hamcrest*.jar" | head -n 1)
java -cp "bin:$JUNIT_JAR:$HAMCREST_JAR" test.TestSuite
