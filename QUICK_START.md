# Quick Start Guide

Get up and running in 5 minutes!

## Step 1: Prerequisites Check

- ✅ Java 17+ installed (`java -version`)
- ✅ Maven installed (`mvn -version`)
- ✅ MySQL running (or use H2 for testing)

## Step 2: Database Setup

### Option A: MySQL (Production-like)

1. Create database:
```sql
CREATE DATABASE auth_system;
```

2. Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/auth_system
spring.datasource.username=root
spring.datasource.password=your_password
```

### Option B: H2 (Quick Testing)

1. Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:authdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
```

2. Comment out MySQL configuration

## Step 3: Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

Or run `AuthSystemApplication.java` from your IDE.

## Step 4: Test the API

### 1. Signup
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

**Save the token from the response!**

### 3. Get Profile (Use token from login)
```bash
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Step 5: Explore

- Check `README.md` for detailed documentation
- Check `API_TESTING_GUIDE.md` for comprehensive API examples
- Review the code to understand:
  - JWT token generation (`JwtUtil.java`)
  - Password hashing (`SecurityConfig.java`)
  - Role-based access (`UserController.java`)
  - Authentication flow (`AuthService.java`)

## Common Issues

**Port 8080 already in use:**
- Change `server.port` in `application.properties`

**Database connection error:**
- Check MySQL is running
- Verify credentials in `application.properties`
- Or switch to H2 for testing

**Build errors:**
- Ensure Java 17+ is installed
- Run `mvn clean install` again

## Next Steps

1. Read the comprehensive `README.md`
2. Test all endpoints using `API_TESTING_GUIDE.md`
3. Explore the codebase to understand the implementation
4. Customize for your needs!

Happy coding! 🚀


