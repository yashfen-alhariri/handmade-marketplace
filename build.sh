#!/bin/bash

# Build Script for Marketplace Final Project
# This script compiles all Java files and sets up the project

echo "======================================"
echo "Marketplace Project - Build Script"
echo "======================================"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if Java is installed
if ! command -v javac &> /dev/null; then
    echo -e "${RED}Error: Java compiler (javac) not found!${NC}"
    echo "Please install JDK 11 or higher"
    exit 1
fi

echo -e "${GREEN}✓ Java compiler found${NC}"
java -version
echo ""

# Create necessary directories
echo "Creating project directories..."
mkdir -p bin
mkdir -p lib
mkdir -p src/models
mkdir -p src/database
mkdir -p src/server
mkdir -p src/client
mkdir -p src/utils
mkdir -p src/test

echo -e "${GREEN}✓ Directories created${NC}"
echo ""

# Check for required JAR files
echo "Checking for required libraries..."

MYSQL_JAR=""
JUNIT_JAR=""
HAMCREST_JAR=""

# Look for MySQL Connector
if [ -f "lib/mysql-connector-java-8.0.33.jar" ]; then
    MYSQL_JAR="lib/mysql-connector-java-8.0.33.jar"
elif [ -f "lib/mysql-connector-j-8.0.33.jar" ]; then
    MYSQL_JAR="lib/mysql-connector-j-8.0.33.jar"
else
    # Try to find any mysql connector
    MYSQL_JAR=$(find lib -name "mysql-connector*.jar" 2>/dev/null | head -n 1)
fi

if [ -z "$MYSQL_JAR" ]; then
    echo -e "${YELLOW}⚠ MySQL Connector not found in lib/${NC}"
    echo "Please download from: https://dev.mysql.com/downloads/connector/j/"
    echo "Place it in the lib/ directory"
    exit 1
fi

echo -e "${GREEN}✓ MySQL Connector found: $MYSQL_JAR${NC}"

# Look for JUnit
JUNIT_JAR=$(find lib -name "junit*.jar" 2>/dev/null | head -n 1)
if [ -z "$JUNIT_JAR" ]; then
    echo -e "${YELLOW}⚠ JUnit not found (required for tests)${NC}"
    echo "Download from: https://junit.org/junit4/"
else
    echo -e "${GREEN}✓ JUnit found: $JUNIT_JAR${NC}"
fi

# Look for Hamcrest (JUnit dependency)
HAMCREST_JAR=$(find lib -name "hamcrest*.jar" 2>/dev/null | head -n 1)
if [ -n "$JUNIT_JAR" ] && [ -z "$HAMCREST_JAR" ]; then
    echo -e "${YELLOW}⚠ Hamcrest not found (required for JUnit)${NC}"
fi

echo ""

# Compile the project
echo "======================================"
echo "Compiling Project..."
echo "======================================"
echo ""

# Compile models
echo "Compiling models..."
if javac -d bin src/models/*.java 2>/dev/null; then
    echo -e "${GREEN}✓ Models compiled${NC}"
else
    echo -e "${RED}✗ Error compiling models${NC}"
    exit 1
fi

# Compile utils
echo "Compiling utilities..."
if javac -d bin src/utils/*.java 2>/dev/null; then
    echo -e "${GREEN}✓ Utilities compiled${NC}"
else
    echo -e "${RED}✗ Error compiling utilities${NC}"
    exit 1
fi

# Compile database manager
echo "Compiling database manager..."
if javac -cp "$MYSQL_JAR" -d bin src/database/*.java src/models/*.java 2>/dev/null; then
    echo -e "${GREEN}✓ Database manager compiled${NC}"
else
    echo -e "${RED}✗ Error compiling database manager${NC}"
    echo "Make sure MySQL Connector is in lib/ directory"
    exit 1
fi

# Compile server
echo "Compiling server..."
if javac -cp "bin:$MYSQL_JAR" -d bin src/server/*.java 2>/dev/null; then
    echo -e "${GREEN}✓ Server compiled${NC}"
else
    echo -e "${RED}✗ Error compiling server${NC}"
    exit 1
fi

# Compile client
echo "Compiling client..."
if javac -cp bin -d bin src/client/*.java 2>/dev/null; then
    echo -e "${GREEN}✓ Client compiled${NC}"
else
    echo -e "${RED}✗ Error compiling client${NC}"
    exit 1
fi

# Compile tests (if JUnit available)
if [ -n "$JUNIT_JAR" ]; then
    echo "Compiling tests..."
    JUNIT_CP="$JUNIT_JAR"
    if [ -n "$HAMCREST_JAR" ]; then
        JUNIT_CP="$JUNIT_JAR:$HAMCREST_JAR"
    fi
    
    if javac -cp "bin:$JUNIT_CP" -d bin src/test/*.java 2>/dev/null; then
        echo -e "${GREEN}✓ Tests compiled${NC}"
    else
        echo -e "${YELLOW}⚠ Tests compilation failed (non-critical)${NC}"
    fi
fi

echo ""
echo "======================================"
echo -e "${GREEN}Build Successful!${NC}"
echo "======================================"
echo ""

# Create run scripts
echo "Creating run scripts..."

# Server run script
cat > run_server.sh << 'EOF'
#!/bin/bash
MYSQL_JAR=$(find lib -name "mysql-connector*.jar" | head -n 1)
java -cp "bin:$MYSQL_JAR" server.MarketplaceServer
EOF
chmod +x run_server.sh
echo -e "${GREEN}✓ Created run_server.sh${NC}"

# Client run script
cat > run_client.sh << 'EOF'
#!/bin/bash
java -cp bin client.MarketplaceClient
EOF
chmod +x run_client.sh
echo -e "${GREEN}✓ Created run_client.sh${NC}"

# Test run script
if [ -n "$JUNIT_JAR" ]; then
cat > run_tests.sh << 'EOF'
#!/bin/bash
JUNIT_JAR=$(find lib -name "junit*.jar" | head -n 1)
HAMCREST_JAR=$(find lib -name "hamcrest*.jar" | head -n 1)
java -cp "bin:$JUNIT_JAR:$HAMCREST_JAR" test.TestSuite
EOF
chmod +x run_tests.sh
echo -e "${GREEN}✓ Created run_tests.sh${NC}"
fi

echo ""
echo "======================================"
echo "Next Steps:"
echo "======================================"
echo ""
echo "1. Setup MySQL database:"
echo "   mysql -u root -p < schema.sql"
echo ""
echo "2. Update database credentials in:"
echo "   src/database/DatabaseManager.java"
echo ""
echo "3. Run the server:"
echo "   ./run_server.sh"
echo "   (or: java -cp \"bin:$MYSQL_JAR\" server.MarketplaceServer)"
echo ""
echo "4. Run the client (in another terminal):"
echo "   ./run_client.sh"
echo "   (or: java -cp bin client.MarketplaceClient)"
echo ""

if [ -n "$JUNIT_JAR" ]; then
echo "5. Run tests:"
echo "   ./run_tests.sh"
echo ""
fi

echo "======================================"
echo -e "${GREEN}Build Complete!${NC}"
echo "======================================"
