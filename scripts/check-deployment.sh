#!/bin/bash

# Deployment Health Check Script for Railway
# This script checks if the deployed application is working correctly

set -e

echo "🔍 Checking Railway deployment health..."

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

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check Railway CLI
if ! command -v railway &> /dev/null; then
    print_error "Railway CLI not found!"
    exit 1
fi

# Get deployment URL
print_status "Getting deployment URL..."
DEPLOY_URL=$(railway domain 2>/dev/null || echo "")

if [ -z "$DEPLOY_URL" ]; then
    print_error "Could not get deployment URL. Is the application deployed?"
    echo "Try: railway status"
    exit 1
fi

print_success "Deployment URL: $DEPLOY_URL"

# Test endpoints
print_status "Testing application endpoints..."

# Test homepage
print_status "Testing homepage..."
if curl -s -o /dev/null -w "%{http_code}" "$DEPLOY_URL" | grep -q "200"; then
    print_success "Homepage is accessible"
else
    print_error "Homepage is not accessible"
fi

# Test gallery
print_status "Testing gallery..."
if curl -s -o /dev/null -w "%{http_code}" "$DEPLOY_URL/products/gallery" | grep -q "200"; then
    print_success "Gallery is accessible"
else
    print_error "Gallery is not accessible"
fi

# Test admin login page
print_status "Testing admin login..."
if curl -s -o /dev/null -w "%{http_code}" "$DEPLOY_URL/admin/login" | grep -q "200"; then
    print_success "Admin login is accessible"
else
    print_error "Admin login is not accessible"
fi

# Test API endpoints
print_status "Testing API endpoints..."
if curl -s -o /dev/null -w "%{http_code}" "$DEPLOY_URL/api/products" | grep -q "200"; then
    print_success "API endpoints are accessible"
else
    print_warning "API endpoints may not be accessible (this might be normal if CORS is configured)"
fi

# Check application logs for errors
print_status "Checking recent logs for errors..."
if railway logs --tail 50 | grep -i "error\|exception\|failed" | head -5; then
    print_warning "Found some errors in logs (see above)"
else
    print_success "No obvious errors in recent logs"
fi

# Show deployment status
print_status "Current deployment status:"
railway status

echo ""
print_success "🎉 Health check completed!"
echo ""
echo "Application URLs:"
echo "  Homepage: $DEPLOY_URL"
echo "  Gallery: $DEPLOY_URL/products/gallery"
echo "  Events: $DEPLOY_URL/bookings/events"
echo "  Admin: $DEPLOY_URL/admin/login"
echo ""
echo "Monitoring commands:"
echo "  railway logs          - View live logs"
echo "  railway status        - Check deployment status"
echo "  railway restart       - Restart if needed"