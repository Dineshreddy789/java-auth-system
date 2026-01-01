# User Authentication & Authorization System

A complete Java-based authentication and authorization system built with Spring Boot, featuring JWT tokens, bcrypt password hashing, and role-based access control.

## 🎯 What You'll Learn

This project demonstrates:

1. **Login / Signup / Forgot Password Flows**
   - User registration with validation
   - Secure login with JWT token generation
   - Password reset functionality with token-based verification

2. **Sessions vs JWT**
   - **JWT (JSON Web Token)**: Stateless authentication used in this project
     - Token contains user identity and roles
     - No server-side session storage needed
     - Scalable and works well with microservices
     - Tokens are sent in Authorization header: `Bearer <token>`
   - **Sessions**: Alternative stateful approach
     - Server stores session data
     - Requires session management and storage
     - Better for immediate token revocation

3. **Secure Password Hashing (bcrypt)**
   - Passwords are hashed using bcrypt algorithm
   - Automatic salt generation for each password
   - Cost factor (strength) of 10 (configurable)
   - Resistant to rainbow table and brute force attacks

4. **Role-Based Access Control (RBAC)**
   - Multiple roles: USER, ADMIN, MODERATOR
   - Endpoints protected by role requirements
   - `@PreAuthorize` annotations for method-level security

5. **Database Schema for Users**
   - Users table with security fields
   - Roles and user-role mapping
   - Password reset tokens table
   - Account locking mechanism

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/authsystem/
│   │   ├── entity/          # JPA entities (User, Role, PasswordResetToken)
│   │   ├── repository/      # Data access layer
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── service/         # Business logic
│   │   ├── controller/      # REST endpoints
│   │   ├── security/        # Security configuration and JWT filter
│   │   ├── util/            # JWT utility class
│   │   └── exception/       # Exception handling
│   └── resources/
│       └── application.properties
database/
└── schema.sql               # Database schema
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (or H2 for testing)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Installation

1. **Clone or download this project**

2. **Set up the database:**
   ```sql
   -- Run the SQL script in database/schema.sql
   -- Or let Hibernate create tables automatically (spring.jpa.hibernate.ddl-auto=update)
   ```

3. **Configure database connection:**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/auth_system
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

4. **Build and run:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   Or run `AuthSystemApplication.java` from your IDE.

5. **Application will start on:** `http://localhost:8080`

## 📡 API Endpoints

### Public Endpoints (No Authentication Required)

#### 1. User Registration (Signup)
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "message": "User registered successfully!"
}
```

#### 2. User Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

#### 3. Forgot Password
```http
POST /api/auth/forgot-password
Content-Type: application/json

{
  "email": "john@example.com"
}
```

**Response:**
```json
{
  "message": "Password reset token generated. Check console for token (in production, this would be sent via email)."
}
```

**Note:** In production, the token should be sent via email. For now, check the console output.

#### 4. Reset Password
```http
POST /api/auth/reset-password
Content-Type: application/json

{
  "token": "reset-token-from-email",
  "newPassword": "newpassword123"
}
```

**Response:**
```json
{
  "message": "Password reset successfully!"
}
```

### Protected Endpoints (Require JWT Token)

Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### 5. Get User Profile
```http
GET /api/user/profile
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["ROLE_USER"]
}
```

#### 6. Admin Only Endpoint
```http
GET /api/user/admin
Authorization: Bearer <admin-token>
```

#### 7. Moderator/Admin Endpoint
```http
GET /api/user/moderator
Authorization: Bearer <moderator-or-admin-token>
```

## 🔐 Security Features

### 1. Password Hashing (bcrypt)
- Passwords are never stored in plain text
- Each password gets a unique salt
- Cost factor determines hashing strength
- Example: `password123` → `$2a$10$N9qo8uLOickgx2ZMRZoMye...`

### 2. JWT Authentication
- Stateless authentication (no server sessions)
- Token contains: username, roles, expiration
- Token format: `Bearer <token>`
- Default expiration: 24 hours

### 3. Account Security
- Account locking after 5 failed login attempts
- Lock duration: 30 minutes
- Failed attempt tracking
- Account enabled/disabled status

### 4. Role-Based Access Control
- **ROLE_USER**: Standard user access
- **ROLE_ADMIN**: Full administrative access
- **ROLE_MODERATOR**: Limited admin privileges
- Method-level security with `@PreAuthorize`

## 🧪 Testing with cURL

### Signup
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

Save the token from the response, then use it:

### Get Profile
```bash
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## 📊 Database Schema

### Users Table
- `id`: Primary key
- `username`: Unique username
- `email`: Unique email
- `password`: bcrypt hashed password
- `enabled`: Account enabled status
- `account_non_locked`: Account lock status
- `failed_login_attempts`: Failed login counter
- `lock_time`: Account lock expiration

### Roles Table
- `id`: Primary key
- `name`: Role name (ROLE_USER, ROLE_ADMIN, etc.)
- `description`: Role description

### User Roles Table
- Many-to-many relationship between users and roles

### Password Reset Tokens Table
- `token`: Unique reset token
- `expiry_date`: Token expiration
- `used`: Whether token has been used

## 🔧 Configuration

### JWT Settings
Edit `application.properties`:
```properties
jwt.secret=your-secret-key-minimum-256-bits
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Database Settings
For MySQL:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/auth_system
spring.datasource.username=root
spring.datasource.password=your_password
```

For H2 (in-memory, testing):
```properties
spring.datasource.url=jdbc:h2:mem:authdb
spring.datasource.driver-class-name=org.h2.Driver
```

## 🎓 Key Concepts Explained

### Sessions vs JWT

**Sessions (Stateful):**
- Server stores session data in memory/database
- Session ID sent to client as cookie
- Can immediately revoke sessions
- Requires session management infrastructure
- Better for sensitive applications

**JWT (Stateless):**
- Token contains all necessary information
- No server-side storage needed
- Scalable across multiple servers
- Cannot easily revoke (until expiration)
- Used in this project

### bcrypt Password Hashing

```java
// Password encoding
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hashedPassword = encoder.encode("password123");
// Result: $2a$10$N9qo8uLOickgx2ZMRZoMye...

// Password verification
boolean matches = encoder.matches("password123", hashedPassword);
```

### Role-Based Access Control

```java
// Method-level security
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> adminEndpoint() { ... }

@PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
public ResponseEntity<?> moderatorEndpoint() { ... }
```

## 🚨 Security Best Practices

1. **Change JWT Secret**: Use a strong, random secret key in production
2. **HTTPS**: Always use HTTPS in production
3. **Token Expiration**: Set appropriate token expiration times
4. **Password Policy**: Enforce strong password requirements
5. **Email Verification**: Add email verification for signup
6. **Rate Limiting**: Implement rate limiting for login attempts
7. **Token Refresh**: Implement refresh tokens for better security

## 📝 Next Steps

- Add email service for password reset
- Implement refresh tokens
- Add two-factor authentication (2FA)
- Add OAuth2 integration
- Implement token blacklisting for logout
- Add API rate limiting
- Add comprehensive unit tests

## 📄 License

This project is for educational purposes.

## 🤝 Contributing

Feel free to fork and modify this project for learning purposes!

---

**Happy Learning! 🎉**


