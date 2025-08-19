#!/bin/bash

# Railway Logs Monitoring Script
# This script provides easy access to Railway application logs

echo "📋 Railway Logs Monitor for Artspiration by Aqsa"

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

# Check Railway CLI
if ! command -v railway &> /dev/null; then
    print_error "Railway CLI not found!"
    exit 1
fi

# Check if logged in
if ! railway whoami &> /dev/null; then
    print_error "Not logged in to Railway"
    exit 1
fi

echo ""
echo "Choose log viewing option:"
echo "1. Live logs (follow)"
echo "2. Recent logs (last 100 lines)"
echo "3. Error logs only"
echo "4. Search logs"
echo "5. Download logs"
echo ""

read -p "Enter your choice (1-5): " choice

case $choice in
    1)
        print_status "Starting live log monitoring... (Press Ctrl+C to stop)"
        railway logs --follow
        ;;
    2)
        print_status "Showing recent logs..."
        railway logs --tail 100
        ;;
    3)
        print_status "Filtering error logs..."
        railway logs --tail 200 | grep -i "error\|exception\|failed\|warn"
        ;;
    4)
        read -p "Enter search term: " search_term
        print_status "Searching logs for: $search_term"
        railway logs --tail 500 | grep -i "$search_term"
        ;;
    5)
        TIMESTAMP=$(date +%Y%m%d-%H%M%S)
        LOG_FILE="railway-logs-$TIMESTAMP.txt"
        print_status "Downloading logs to: $LOG_FILE"
        railway logs --tail 1000 > "$LOG_FILE"
        print_success "Logs saved to: $LOG_FILE"
        ;;
    *)
        print_error "Invalid choice"
        exit 1
        ;;
esac

echo ""
print_status "Useful Railway commands:"
echo "  railway logs --follow     - Live log monitoring"
echo "  railway logs --tail 100   - Recent logs"
echo "  railway status            - Deployment status"
echo "  railway restart           - Restart application"
echo "  railway variables         - View environment variables"