  #!/bin/bash

  # Railway Rollback Script
  # This script helps rollback to a previous deployment if issues occur

  set -e

  echo "🔄 Railway Rollback Script..."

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

  # Check if logged in
  if ! railway whoami &> /dev/null; then
      print_error "Not logged in to Railway"
      exit 1
  fi

  print_status "Checking deployment history..."

  # Show recent deployments
  echo ""
  print_status "Recent deployments:"
  railway status

  echo ""
  print_warning "⚠️  ROLLBACK NOTICE ⚠️"
  echo "Railway doesn't have a direct rollback command."
  echo "To rollback, you need to:"
  echo ""
  echo "1. Identify the Git commit you want to rollback to"
  echo "2. Reset your Git repository to that commit"
  echo "3. Redeploy the application"
  echo ""

  read -p "Do you want to see Git commit history? (y/n): " show_git

  if [[ $show_git =~ ^[Yy]$ ]]; then
      echo ""
      print_status "Recent Git commits:"
      git log --oneline -10
      echo ""
  fi

  read -p "Enter the Git commit hash to rollback to (or press Enter to cancel): " commit_hash

  if [ -z "$commit_hash" ]; then
      print_status "Rollback cancelled"
      exit 0
  fi

  # Confirm rollback
  echo ""
  print_warning "⚠️  This will reset your code to commit: $commit_hash"
  print_warning "⚠️  Any uncommitted changes will be lost!"
  echo ""
  read -p "Are you sure you want to continue? (yes/no): " confirm

  if [ "$confirm" != "yes" ]; then
      print_status "Rollback cancelled"
      exit 0
  fi

  # Create backup branch
  print_status "Creating backup branch..."
  BACKUP_BRANCH="backup-$(date +%Y%m%d-%H%M%S)"
  git checkout -b "$BACKUP_BRANCH"
  git checkout main

  print_success "Backup branch created: $BACKUP_BRANCH"

  # Reset to specified commit
  print_status "Resetting to commit: $commit_hash"
  git reset --hard "$commit_hash"

  # Rebuild application
  print_status "Rebuilding application..."
  ./scripts/build.sh

  # Redeploy
  print_status "Redeploying to Railway..."
  if railway up --detach; then
      print_success "Rollback deployment initiated"

      echo ""
      print_success "🎉 Rollback completed!"
      echo ""
      echo "What happened:"
      echo "  1. Created backup branch: $BACKUP_BRANCH"
      echo "  2. Reset main branch to: $commit_hash"
      echo "  3. Rebuilt and redeployed application"
      echo ""
      echo "Monitor the deployment:"
      echo "  railway logs"
      echo "  railway status"
      echo ""
      echo "If you need to restore the backup:"
      echo "  git checkout $BACKUP_BRANCH"
      echo "  git checkout main"
      echo "  git merge $BACKUP_BRANCH"

  else
      print_error "Rollback deployment failed!"
      echo ""
      echo "To restore your previous state:"
      echo "  git checkout $BACKUP_BRANCH"
      echo "  git checkout main"
      echo "  git merge $BACKUP_BRANCH"
      exit 1
  fi