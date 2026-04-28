#!/bin/bash
MYSQL_JAR=$(find lib -name "mysql-connector*.jar" | head -n 1)
java -cp "bin:$MYSQL_JAR" server.MarketplaceServer
