#!/bin/bash
# Build script for Employee Management System (BST)
# Run this script to compile and run the project without Maven

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

# Dependency versions
JACKSON_VERSION="2.17.0"
OPENCSV_VERSION="5.8"
JUNIT_VERSION="5.10.0"
APACHE_COMMONS_VERSION="1.9.0"

# Dependency URLs
DEPS_DIR="$PROJECT_DIR/deps"
mkdir -p "$DEPS_DIR"

# Download dependencies if not present
download_dep() {
    local url=$1
    local filename=$2
    if [ ! -f "$DEPS_DIR/$filename" ]; then
        echo "Downloading $filename..."
        curl -L -o "$DEPS_DIR/$filename" "$url" 2>/dev/null || wget -q -O "$DEPS_DIR/$filename" "$url"
    fi
}

echo "Setting up dependencies..."

# Jackson dependencies
download_dep "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/${JACKSON_VERSION}/jackson-databind-${JACKSON_VERSION}.jar" "jackson-databind-${JACKSON_VERSION}.jar"
download_dep "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/${JACKSON_VERSION}/jackson-core-${JACKSON_VERSION}.jar" "jackson-core-${JACKSON_VERSION}.jar"
download_dep "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/${JACKSON_VERSION}/jackson-annotations-${JACKSON_VERSION}.jar" "jackson-annotations-${JACKSON_VERSION}.jar"

# OpenCSV
download_dep "https://repo1.maven.org/maven2/com/opencsv/opencsv/${OPENCSV_VERSION}/opencsv-${OPENCSV_VERSION}.jar" "opencsv-${OPENCSV_VERSION}.jar"
# OpenCSV dependencies
download_dep "https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.13.0/commons-lang3-3.13.0.jar" "commons-lang3-3.13.0.jar"
download_dep "https://repo1.maven.org/maven2/org/apache/commons/commons-text/1.10.0/commons-text-1.10.0.jar" "commons-text-1.10.0.jar"
download_dep "https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.9.4/commons-beanutils-1.9.4.jar" "commons-beanutils-1.9.4.jar"
download_dep "https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2.2/commons-collections-3.2.2.jar" "commons-collections-3.2.2.jar"
download_dep "https://repo1.maven.org/maven2/commons-logging/commons-logging/1.2/commons-logging-1.2.jar" "commons-logging-1.2.jar"

# JUnit 5
download_dep "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/${JUNIT_VERSION}/junit-jupiter-api-${JUNIT_VERSION}.jar" "junit-jupiter-api-${JUNIT_VERSION}.jar"
download_dep "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-engine/${JUNIT_VERSION}/junit-jupiter-engine-${JUNIT_VERSION}.jar" "junit-jupiter-engine-${JUNIT_VERSION}.jar"
download_dep "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-commons/1.10.0/junit-platform-commons-1.10.0.jar" "junit-platform-commons-1.10.0.jar"
download_dep "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-engine/1.10.0/junit-platform-engine-1.10.0.jar" "junit-platform-engine-1.10.0.jar"
download_dep "https://repo1.maven.org/maven2/org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar" "apiguardian-api-1.1.2.jar"
download_dep "https://repo1.maven.org/maven2/org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.jar" "opentest4j-1.3.0.jar"

# Build classpath
CP=$(find "$DEPS_DIR" -name "*.jar" | tr '\n' ':')

# Compile main sources
echo "Compiling main sources..."
mkdir -p target/classes
javac -cp "$CP" -d target/classes \
    $(find src/main/java -name "*.java")

# Compile test sources
echo "Compiling test sources..."
mkdir -p target/test-classes
javac -cp "$CP:target/classes" -d target/test-classes \
    $(find src/test/java -name "*.java")

echo "Build successful!"

# Run tests if requested
if [ "$1" = "test" ]; then
    echo "Running tests..."
    # Use JUnit Platform Console Launcher
    download_dep "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.0/junit-platform-console-standalone-1.10.0.jar" "junit-platform-console-standalone-1.10.0.jar"
    java -jar "$DEPS_DIR/junit-platform-console-standalone-1.10.0.jar" \
        --class-path "target/classes:target/test-classes:$CP" \
        --scan-class-path
fi

# Run application if requested
if [ "$1" = "run" ]; then
    echo "Starting Employee Management System..."
    java -cp "target/classes:$CP" com.employee.bst.Main "${@:2}"
fi