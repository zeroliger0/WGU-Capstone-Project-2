#!/bin/bash

# Environment Setup Script for Railway Deployment
# This script helps configure all necessary environment variables

echo "🔧 Environment Setup for Railway Deployment"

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
    print_error "Railway CLI not found! Please install it first."
    echo "npm install -g @railway/cli"
    exit 1
fi

echo ""
echo "This script will help you configure environment variables for Railway deployment."
echo "You can skip any optional variables by pressing Enter."
echo ""

# Required variables
echo "📋 REQUIRED VARIABLES:"
echo ""

# Spring Profile
print_status "Setting Spring profile to production..."
railway variables set SPRING_PROFILES_ACTIVE=prod
print_success "SPRING_PROFILES_ACTIVE=prod"

# Database configuration
echo ""
print_status "Database Configuration:"
echo "Railway will automatically provide DATABASE_URL, MYSQLUSER, and MYSQLPASSWORD"
echo "when you add a MySQL service. If you haven't added MySQL yet:"
echo ""
read -p "Add MySQL database service now? (y/n): " add_mysql

if [[ $add_mysql =~ ^[Yy]$ ]]; then
    railway add mysql
    print_success "MySQL service added"

    # Set database-specific variables
    railway variables set DATABASE_DRIVER=com.mysql.cj.jdbc.Driver
    railway variables set DATABASE_DIALECT=org.hibernate.dialect.MySQLDialect
    print_success "Database configuration completed"
fi

# Email configuration
echo ""
print_status "📧 Email Configuration (for order confirmations):"
echo "You need a Gmail account with App Password enabled."
echo "See: https://support.google.com/accounts/answer/185833"
echo ""

read -p "Gmail username: " mail_username
if [ ! -z "$mail_username" ]; then
    railway variables set MAIL_USERNAME="$mail_username"

    read -s -p "Gmail app password: " mail_password
    echo ""
    if [ ! -z "$mail_password" ]; then
        railway variables set MAIL_PASSWORD="$mail_password"
        print_success "Email configuration set"
    fi
else
    print_warning "Email configuration skipped - order confirmations won't work"
fi

# Optional variables
echo ""
echo "🔧 OPTIONAL VARIABLES:"
echo ""

# PayPal configuration
print_status "💳 PayPal Configuration (for payment processing):"
echo "Get these from: https://developer.paypal.com/developer/applications/"
echo ""

read -p "PayPal Client ID (sandbox): " paypal_client_id
if [ ! -z "$paypal_client_id" ]; then
    railway variables set PAYPAL_CLIENT_ID="$paypal_client_id"

    read -s -p "PayPal Client Secret: " paypal_client_secret
    echo ""
    if [ ! -z "$paypal_client_secret" ]; then
        railway variables set PAYPAL_CLIENT_SECRET="$paypal_client_secret"
        print_success "PayPal configuration set"
    fi
else
    print_warning "PayPal configuration skipped - only manual payments will work"
fi

# Admin credentials
echo ""
print_status "👤 Admin Credentials:"
read -p "Admin username (default: admin): " admin_username
admin_username=${admin_username:-admin}

read -s -p "Admin password (default: admin123): " admin_password
admin_password=${admin_password:-admin123}
echo ""

railway variables set ADMIN_USERNAME="$admin_username"
railway variables set ADMIN_PASSWORD="$admin_password"
print_success "Admin credentials set"

# Show all configured variables
echo ""
print_status "📋 All configured environment variables:"
railway variables

echo ""
print_success "🎉 Environment setup completed!"
echo ""
echo "Next steps:"
echo "1. Deploy your application: ./scripts/deploy.sh"
echo "2. Check deployment health: ./scripts/check-deployment.sh"
echo "3. Monitor logs: ./scripts/logs.sh"
echo ""
echo "Important URLs after deployment:"
echo "  - Homepage: https://your-app.railway.app"
echo "  - Gallery: https://your-app.railway.app/products/gallery"
echo "  - Admin: https://your-app.railway.app/admin/login"