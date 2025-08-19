#!/bin/bash

# Local Testing Script for Artspiration by Aqsa
# This script runs the application locally for testing before deployment

set -e

echo "🧪 Starting local test environment..."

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

# Check if application is built
if [ ! -f "target/artspiration-by-aqsa-1.0.0.jar" ]; then
    print_status "Application not built. Building now..."
    ./scripts/build.sh
fi

# Set local environment variables
export SPRING_PROFILES_ACTIVE=dev
export SERVER_PORT=8080

print_status "Starting application with development profile..."
print_status "Application will be available at: http://localhost:8080"
print_status "H2 Database console: http://localhost:8080/h2-console"
print_status "Admin login: http://localhost:8080/admin/login (admin/admin123)"

echo ""
print_status "Press Ctrl+C to stop the application"
echo ""

# Start the application
java -Dserver.port=8080 -Dspring.profiles.active=dev -jar target/artspiration-by-aqsa-1.0.0.jar