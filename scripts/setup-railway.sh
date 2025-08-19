#!/bin/bash

# Railway Setup Script for Artspiration by Aqsa
# This script helps set up a new Railway project with all required configurations

set -e

echo "🛠️  Setting up Railway project for Artspiration by Aqsa..."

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

# Check if Railway CLI is installed
if ! command -v railway &> /dev/null; then
    print_error "Railway CLI is not installed!"
    echo ""
    echo "Please install Railway CLI first:"
    echo "npm install -g @railway/cli"
    echo ""
    echo "Or visit: https://docs.railway.app/develop/cli"
    exit 1
fi

print_success "Railway CLI found"

# Login to Railway
print_status "Checking Railway authentication..."
if ! railway whoami &> /dev/null; then
    print_warning "Not logged in to Railway"
    echo "Please log in to Railway:"
    railway login
fi

print_success "Authenticated with Railway"

# Initialize Railway project
print_status "Initializing Railway project..."
if railway init; then
    print_success "Railway project initialized"
else
    print_warning "Project may already be initialized"
fi

# Set up environment variables
print_status "Setting up environment variables..."

echo ""
echo "🔧 Setting up required environment variables..."
echo "You'll need to provide values for the following:"

# Database configuration
print_status "Setting up database configuration..."
echo ""
echo "Railway will automatically provide DATABASE_URL, MYSQLUSER, and MYSQLPASSWORD"
echo "when you add a MySQL database service."
echo ""
read -p "Do you want to add a MySQL database service now? (y/n): " add_db

if [[ $add_db =~ ^[Yy]$ ]]; then
    print_status "Adding MySQL database..."
    railway add mysql
    print_success "MySQL database added"
else
    print_warning "Skipping database setup. You can add it later with: railway add mysql"
fi

# Email configuration
echo ""
print_status "Email configuration (for order confirmations)..."
read -p "Enter Gmail username for email notifications: " mail_username
read -s -p "Enter Gmail app password: " mail_password
echo ""

if [ ! -z "$mail_username" ] && [ ! -z "$mail_password" ]; then
    railway variables set MAIL_USERNAME="$mail_username"
    railway variables set MAIL_PASSWORD="$mail_password"
    print_success "Email configuration set"
else
    print_warning "Email configuration skipped"
fi

# PayPal configuration (optional)
echo ""
print_status "PayPal configuration (optional - for payment processing)..."
read -p "Enter PayPal Client ID (or press Enter to skip): " paypal_client_id
if [ ! -z "$paypal_client_id" ]; then
    read -s -p "Enter PayPal Client Secret: " paypal_client_secret
    echo ""
    railway variables set PAYPAL_CLIENT_ID="$paypal_client_id"
    railway variables set PAYPAL_CLIENT_SECRET="$paypal_client_secret"
    print_success "PayPal configuration set"
else
    print_warning "PayPal configuration skipped"
fi

# Admin credentials
echo ""
print_status "Admin credentials configuration..."
read -p "Enter admin username (default: admin): " admin_username
admin_username=${admin_username:-admin}
read -s -p "Enter admin password (default: admin123): " admin_password
admin_password=${admin_password:-admin123}
echo ""

railway variables set ADMIN_USERNAME="$admin_username"
railway variables set ADMIN_PASSWORD="$admin_password"
print_success "Admin credentials set"

# Set Spring profile
railway variables set SPRING_PROFILES_ACTIVE="prod"
print_success "Spring profile set to production"

# Show current variables
echo ""
print_status "Current environment variables:"
railway variables

echo ""
print_success "🎉 Railway setup completed!"
echo ""
echo "Next steps:"
echo "1. Deploy your application: ./scripts/deploy.sh"
echo "2. Or use: railway up"
echo "3. Monitor deployment: railway logs"
echo "4. Check status: railway status"
echo ""
echo "Useful commands:"
echo "  railway variables set KEY=value  - Set environment variable"
echo "  railway domain                   - Set up custom domain"
echo "  railway logs                     - View application logs"
echo "  railway restart                  - Restart application"