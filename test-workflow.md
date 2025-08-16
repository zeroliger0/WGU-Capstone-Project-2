# Complete Testing Workflow for Artspiration by Aqsa

## 🚀 **Starting the Application**

### **Method 1: Using IntelliJ (Recommended)**
1. **Start Spring Boot Backend:**
   - Click the green play button next to "ArtspirationByAqsaApplication"
   - OR right-click the main class and select "Run"
   - Backend will start on `http://localhost:8080`

2. **Start Angular Frontend:**
   ```bash
   cd frontend
   npm start
   ```
   - Frontend will start on `http://localhost:4200`

### **Method 2: Using Command Line**
1. **Start Spring Boot Backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Start Angular Frontend:**
   ```bash
   cd frontend
   npm start
   ```

## 🧪 **Complete Testing Checklist**

### **1. Database Setup & Connection Testing**

**H2 Database Console:**
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

**IntelliJ Database Connection:**
- Add H2 data source with above credentials
- Browse tables: `PRODUCTS`, `ORDERS`, `BOOKING_REQUESTS`, `USERS`

### **2. Backend API Testing**

**Test these endpoints using browser or Postman:**

**Products API:**
- `GET http://localhost:8080/api/products` - Get all products
- `GET http://localhost:8080/api/products/featured` - Get featured products
- `GET http://localhost:8080/api/products/1` - Get specific product
- `GET http://localhost:8080/api/products/search?query=calligraphy` - Search products

**Orders API:**
- `GET http://localhost:8080/api/orders` - Get all orders
- `POST http://localhost:8080/api/orders/submit` - Submit new order

**Bookings API:**
- `GET http://localhost:8080/api/bookings` - Get all bookings
- `POST http://localhost:8080/api/bookings/submit` - Submit new booking

**Admin API:**
- `GET http://localhost:8080/api/admin/dashboard` - Get dashboard stats

### **3. Frontend Testing (Angular)**

**Public Pages:**
- `http://localhost:4200/` - Homepage with featured products
- `http://localhost:4200/gallery` - Product gallery with search/filter
- `http://localhost:4200/product/1` - Product detail page
- `http://localhost:4200/events` - Event booking page
- `http://localhost:4200/custom-request` - Custom artwork request
- `http://localhost:4200/order/1` - Order form for product
- `http://localhost:4200/confirmation/order/123` - Order confirmation

**Admin Pages:**
- `http://localhost:4200/admin` - Admin dashboard
- `http://localhost:4200/admin/products` - Product management
- `http://localhost:4200/admin/orders` - Order management
- `http://localhost:4200/admin/bookings` - Booking management
- `http://localhost:4200/admin/reports` - Reports and analytics

### **4. Backend Admin Interface (Thymeleaf)**

**Admin Pages:**
- `http://localhost:8080/admin/dashboard` - Admin dashboard
- `http://localhost:8080/admin/products` - Product management
- `http://localhost:8080/admin/products/add` - Add new product
- `http://localhost:8080/admin/orders` - Order management
- `http://localhost:8080/admin/bookings` - Booking management

### **5. End-to-End Testing Scenarios**

**Scenario 1: Customer Orders Product**
1. Visit Angular frontend homepage (`http://localhost:4200`)
2. Browse gallery and select a product
3. Click "Order Now" and fill out order form
4. Submit order and see confirmation
5. Check database for new order record
6. Check Spring Boot admin to see the order

**Scenario 2: Customer Books Event**
1. Visit events page (`http://localhost:4200/events`)
2. Fill out booking form with event details
3. Submit booking request
4. Check database for new booking record
5. Check admin interface to manage the booking

**Scenario 3: Admin Manages Products**
1. Access Spring Boot admin (`http://localhost:8080/admin/products`)
2. Add a new product with all details
3. Check database to see the new product
4. Edit the product and verify changes
5. Check Angular frontend to see the product in gallery

**Scenario 4: Admin Processes Orders**
1. Create an order through frontend
2. Access admin orders page (`http://localhost:8080/admin/orders`)
3. Update order status from PENDING to CONFIRMED
4. Verify status change in database

## 🔍 **Database Monitoring in IntelliJ**

### **Real-time Database Monitoring:**
1. **Connect to H2 Database** in IntelliJ Database tool
2. **Keep Database Tool Window Open** while testing
3. **Refresh Tables** after each operation to see changes
4. **Run Custom Queries** to verify data integrity:

```sql
-- Check all products
SELECT * FROM products ORDER BY created_at DESC;

-- Check recent orders
SELECT o.*, p.title as product_title
FROM orders o
LEFT JOIN products p ON o.product_id = p.id
ORDER BY o.created_at DESC;

-- Check booking requests
SELECT * FROM booking_requests ORDER BY created_at DESC;

-- Check order statistics
SELECT status, COUNT(*) as count, SUM(total_amount) as revenue
FROM orders
GROUP BY status;
```

## 🐛 **Common Issues & Solutions**

**Issue 1: Angular can't connect to backend**
- **Solution:** Make sure Spring Boot is running on port 8080
- **Check:** `http://localhost:8080/api/products` returns JSON

**Issue 2: Database changes not visible**
- **Solution:** Refresh the database connection in IntelliJ
- **Check:** Verify H2 console shows the same data

**Issue 3: CORS errors in browser console**
- **Solution:** Spring Boot security config allows all origins
- **Check:** Browser network tab for failed requests

**Issue 4: Template not found errors**
- **Solution:** All Thymeleaf templates are now created
- **Check:** Verify files exist in `src/main/resources/templates/`

## 📊 **Success Indicators**

✅ **Backend Working:** API endpoints return JSON data
✅ **Frontend Working:** Angular pages load without errors
✅ **Database Working:** Can view and modify data in IntelliJ
✅ **Integration Working:** Frontend can submit forms to backend
✅ **Admin Working:** Can manage products, orders, and bookings

## 🎯 **Next Steps for Full Testing**

1. **Test all CRUD operations** (Create, Read, Update, Delete)
2. **Verify form validations** work on both frontend and backend
3. **Test search and filtering** functionality
4. **Check responsive design** on different screen sizes
5. **Verify error handling** for invalid inputs
6. **Test pagination** with large datasets