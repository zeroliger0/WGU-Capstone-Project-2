#!/bin/bash

# Build Script for Artspiration by Aqsa
# This script builds both the Spring Boot backend and Angular frontend

set -e

echo "🔨 Building Artspiration by Aqsa application..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if we're in the project root
if [ ! -f "pom.xml" ]; then
    print_error "pom.xml not found! Please run this script from the project root directory."
    exit 1
fi

# Clean previous builds
print_status "Cleaning previous builds..."
./mvnw clean
print_success "Clean completed"

# Build Spring Boot application
print_status "Building Spring Boot application..."
if ./mvnw package -DskipTests; then
    print_success "Spring Boot build completed"
else
    print_error "Spring Boot build failed!"
    exit 1
fi

# Check if Angular frontend exists
if [ -d "frontend" ]; then
    print_status "Building Angular frontend..."
    cd frontend

    # Install dependencies if node_modules doesn't exist
    if [ ! -d "node_modules" ]; then
        print_status "Installing Angular dependencies..."
        npm install
    fi

    # Build Angular application
    if npm run build:prod; then
        print_success "Angular build completed"
    else
        print_error "Angular build failed!"
        exit 1
    fi

    cd ..
else
    print_status "No Angular frontend found, skipping..."
fi

# Verify build artifacts
print_status "Verifying build artifacts..."

if [ -f "target/artspiration-by-aqsa-1.0.0.jar" ]; then
    print_success "Spring Boot JAR file created: target/artspiration-by-aqsa-1.0.0.jar"

    # Show JAR file size
    JAR_SIZE=$(du -h target/artspiration-by-aqsa-1.0.0.jar | cut -f1)
    print_status "JAR file size: $JAR_SIZE"
else
    print_error "Spring Boot JAR file not found!"
    exit 1
fi

if [ -d "frontend/dist" ]; then
    print_success "Angular build artifacts created: frontend/dist/"
else
    print_status "No Angular build artifacts (frontend-only deployment not configured)"
fi

# Test the JAR file
print_status "Testing JAR file..."
if java -jar target/artspiration-by-aqsa-1.0.0.jar --help &> /dev/null; then
    print_success "JAR file is executable"
else
    print_warning "Could not test JAR file execution (this may be normal)"
fi

echo ""
print_success "🎉 Build completed successfully!"
echo ""
echo "Build artifacts:"
echo "  - Spring Boot JAR: target/artspiration-by-aqsa-1.0.0.jar"
if [ -d "frontend/dist" ]; then
    echo "  - Angular build: frontend/dist/"
fi
echo ""
echo "Next steps:"
echo "  1. Deploy to Railway: ./scripts/deploy.sh"
echo "  2. Or manually: railway up"
echo "  3. Test locally: java -jar target/artspiration-by-aqsa-1.0.0.jar"