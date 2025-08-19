# Railway Deployment Guide
## Artspiration by Aqsa - Automated Deployment

This guide covers automated deployment to Railway cloud platform.

---

## 🚀 **Quick Deployment**

### **Prerequisites**
1. **Railway CLI installed**:
   ```bash
   npm install -g @railway/cli
   ```

2. **Railway account**: Sign up at [railway.app](https://railway.app)

3. **Git repository**: Your code should be in a Git repository

### **One-Command Deployment**
```bash
# Make scripts executable
chmod +x scripts/*.sh

# Run complete setup and deployment
./scripts/setup-railway.sh && ./scripts/deploy.sh
```

---

## 📋 **Step-by-Step Deployment**

### **Step 1: Initial Setup**
```bash
# Set up Railway project and environment variables
./scripts/setup-railway.sh
```

This script will:
- Initialize Railway project
- Set up MySQL database
- Configure email settings
- Set PayPal credentials (optional)
- Configure admin credentials

### **Step 2: Build Application**
```bash
# Build the application
./scripts/build.sh
```

This script will:
- Clean previous builds
- Build Spring Boot JAR
- Build Angular frontend (if present)
- Verify build artifacts

### **Step 3: Deploy**
```bash
# Deploy to Railway
./scripts/deploy.sh
```

This script will:
- Run pre-deployment checks
- Validate environment variables
- Deploy to Railway
- Provide deployment URL

### **Step 4: Verify Deployment**
```bash
# Check deployment health
./scripts/check-deployment.sh
```

This script will:
- Test all major endpoints
- Check for errors in logs
- Verify application is running

---

## 🔧 **Manual Railway Commands**

### **Basic Commands**
```bash
# Login to Railway
railway login

# Initialize project
railway init

# Deploy application
railway up

# Check status
railway status

# View logs
railway logs

# Set environment variable
railway variables set KEY=value

# Add database
railway add mysql
```

### **Environment Variables**
```bash
# View all variables
railway variables

# Set required variables
railway variables set SPRING_PROFILES_ACTIVE=prod
railway variables set MAIL_USERNAME=your-gmail@gmail.com
railway variables set MAIL_PASSWORD=your-app-password
railway variables set ADMIN_USERNAME=admin
railway variables set ADMIN_PASSWORD=your-secure-password

# Optional PayPal variables
railway variables set PAYPAL_CLIENT_ID=your-paypal-client-id
railway variables set PAYPAL_CLIENT_SECRET=your-paypal-secret
```

---

## 📁 **Deployment Files Included**

### **Configuration Files**
- `railway.json` - Railway deployment configuration
- `nixpacks.toml` - Build configuration
- `Procfile` - Process definition for Railway

### **Automation Scripts**
- `scripts/setup-railway.sh` - Initial Railway setup
- `scripts/deploy.sh` - Automated deployment
- `scripts/build.sh` - Build automation
- `scripts/check-deployment.sh` - Health checks
- `scripts/rollback.sh` - Rollback procedures
- `scripts/logs.sh` - Log monitoring
- `scripts/environment-setup.sh` - Environment configuration

### **Application Configuration**
- `src/main/resources/application-prod.properties` - Production settings
- `src/main/resources/application-dev.properties` - Development settings

---

## 🔒 **Environment Variables Reference**

### **Required Variables**
| Variable | Description | Example |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Spring profile | `prod` |
| `DATABASE_URL` | MySQL connection string | Auto-provided by Railway |
| `MYSQLUSER` | Database username | Auto-provided by Railway |
| `MYSQLPASSWORD` | Database password | Auto-provided by Railway |
| `MAIL_USERNAME` | Gmail username | `your-email@gmail.com` |
| `MAIL_PASSWORD` | Gmail app password | `your-app-password` |

### **Optional Variables**
| Variable | Description | Default |
|----------|-------------|---------|
| `PAYPAL_CLIENT_ID` | PayPal sandbox client ID | Empty (manual payments only) |
| `PAYPAL_CLIENT_SECRET` | PayPal sandbox secret | Empty |
| `ADMIN_USERNAME` | Admin login username | `admin` |
| `ADMIN_PASSWORD` | Admin login password | `admin123` |

---

## 🧪 **Testing Deployment**

### **Local Testing**
```bash
# Test locally before deploying
./scripts/local-test.sh
```

### **Production Testing**
```bash
# Test deployed application
./scripts/check-deployment.sh
```

### **Monitor Logs**
```bash
# Monitor application logs
./scripts/logs.sh
```

---

## 🔄 **Maintenance Commands**

### **Update Deployment**
```bash
# After making code changes
git add .
git commit -m "Your changes"
./scripts/deploy.sh
```

### **Restart Application**
```bash
railway restart
```

### **Update Environment Variables**
```bash
railway variables set KEY=new-value
railway restart  # Restart to apply changes
```

### **Rollback Deployment**
```bash
./scripts/rollback.sh
```

---

## 🐛 **Troubleshooting**

### **Common Issues**

**1. Build Failures**
```bash
# Check build locally first
./scripts/build.sh

# Check Maven dependencies
./mvnw dependency:tree
```

**2. Database Connection Issues**
```bash
# Verify database service is added
railway status

# Check database variables
railway variables | grep -i mysql
```

**3. Email Not Working**
```bash
# Verify email configuration
railway variables | grep MAIL

# Test email settings locally
./scripts/local-test.sh
```

**4. Application Won't Start**
```bash
# Check logs for errors
railway logs

# Verify environment variables
railway variables

# Check application status
railway status
```

### **Log Analysis**
```bash
# View recent errors
railway logs | grep -i "error\|exception"

# Monitor live logs
railway logs --follow

# Download logs for analysis
railway logs > deployment-logs.txt
```

---

## 📊 **Deployment Checklist**

### **Pre-Deployment**
- [ ] Code is committed to Git
- [ ] All tests pass locally
- [ ] Environment variables configured
- [ ] Database service added
- [ ] Build completes successfully

### **Post-Deployment**
- [ ] Application starts without errors
- [ ] Homepage loads correctly
- [ ] Database connections work
- [ ] Email notifications work
- [ ] Admin login functions
- [ ] PayPal integration works (if configured)

### **Production Verification**
- [ ] All major features tested
- [ ] Performance is acceptable
- [ ] Security features work
- [ ] Error handling works
- [ ] Logs show no critical errors

---

## 🎯 **Success Criteria**

Your deployment is successful when:
- ✅ Application is accessible via Railway URL
- ✅ All major features work in production
- ✅ Database operations function correctly
- ✅ Email notifications are sent
- ✅ Admin panel is accessible
- ✅ No critical errors in logs

---

**These scripts provide complete automation for Railway deployment and maintenance of your Artspiration by Aqsa application!**