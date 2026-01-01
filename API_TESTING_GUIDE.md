# API Testing Guide

This guide provides examples for testing all authentication endpoints.

## Prerequisites

1. Start the application: `mvn spring-boot:run`
2. Application runs on: `http://localhost:8080`

## Testing with Postman/Thunder Client

### 1. User Signup

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/auth/signup`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "firstName": "Test",
  "lastName": "User"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "User registered successfully!"
}
```

### 2. User Login

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/auth/login`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "username": "testuser",
  "password": "password123"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "testuser",
  "email": "test@example.com",
  "roles": ["ROLE_USER"]
}
```

**⚠️ Save the token for subsequent requests!**

### 3. Get User Profile (Protected)

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/user/profile`
- Headers: 
  - `Authorization: Bearer <your-token-here>`
  - `Content-Type: application/json`

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "username": "testuser",
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "roles": ["ROLE_USER"]
}
```

### 4. Forgot Password

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/auth/forgot-password`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "email": "test@example.com"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "Password reset token generated. Check console for token (in production, this would be sent via email)."
}
```

**Note:** Check the application console/logs for the reset token.

### 5. Reset Password

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/auth/reset-password`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "token": "<token-from-console>",
  "newPassword": "newpassword123"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "Password reset successfully!"
}
```

### 6. Admin Endpoint (Requires ADMIN role)

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/user/admin`
- Headers: 
  - `Authorization: Bearer <admin-token>`
  - `Content-Type: application/json`

**Expected Response (200 OK):**
```json
{
  "message": "Admin access granted!"
}
```

**Note:** To test this, you need to create a user with ADMIN role. You can do this by:
1. Running the SQL script to insert an admin user
2. Or modifying the signup service to assign ADMIN role for testing

## Testing with cURL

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

### Get Profile (Replace YOUR_TOKEN with actual token)
```bash
curl -X GET http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

### Forgot Password
```bash
curl -X POST http://localhost:8080/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com"
  }'
```

### Reset Password (Replace TOKEN with actual token)
```bash
curl -X POST http://localhost:8080/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "token": "TOKEN",
    "newPassword": "newpassword123"
  }'
```

## Testing Error Scenarios

### 1. Invalid Login Credentials
```json
{
  "username": "testuser",
  "password": "wrongpassword"
}
```
**Expected:** 401 Unauthorized

### 2. Duplicate Username/Email
Try signing up with the same username or email twice.
**Expected:** 400 Bad Request with error message

### 3. Invalid Token
Use an invalid or expired token in Authorization header.
**Expected:** 401 Unauthorized

### 4. Missing Required Fields
Try signup without username or password.
**Expected:** 400 Bad Request with validation errors

### 5. Account Locked
Try logging in with wrong password 5+ times.
**Expected:** Account locked for 30 minutes

## Creating an Admin User (SQL)

To create an admin user for testing, run this SQL (after creating a user):

```sql
-- First, create a user through signup endpoint, then:
UPDATE users SET enabled = TRUE WHERE username = 'testuser';

-- Add ADMIN role
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'testuser' AND r.name = 'ROLE_ADMIN';
```

Or use bcrypt to hash a password and insert directly:

```sql
-- Password: Admin123! (bcrypt hash)
INSERT INTO users (username, email, password, first_name, last_name, enabled, account_non_locked)
VALUES ('admin', 'admin@example.com', 
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Admin', 'User', TRUE, TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';
```

## Tips

1. **Token Storage**: Save the JWT token from login response for authenticated requests
2. **Token Format**: Always include "Bearer " prefix: `Authorization: Bearer <token>`
3. **Token Expiration**: Tokens expire after 24 hours (configurable)
4. **Password Reset**: Tokens expire after 1 hour
5. **Account Lock**: Account locks after 5 failed login attempts for 30 minutes


