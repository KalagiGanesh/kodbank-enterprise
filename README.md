# Kod Banking Application

A secure banking application with user registration, authentication, and balance checking functionality.

## Features

- User registration with default balance of $100,000
- Secure login with JWT token authentication
- Balance checking with animated display
- Role-based access control (Customer role by default)
- MySQL database integration with Aiven
- Password encryption using BCrypt

## Architecture

### Database Tables

1. **KodUser**
   - uid (Primary Key)
   - username (Unique)
   - email (Unique)
   - password (Encrypted)
   - balance (Default: 100000.0)
   - phone
   - role (Default: 'customer')

2. **UserToken**
   - tid (Primary Key)
   - token
   - uid (Foreign Key)
   - expiry

### Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security
- JWT for authentication
- MySQL with JPA/Hibernate
- BCrypt for password hashing
- HTML/CSS/JavaScript for frontend

## How to Run

1. Make sure you have Java 17 and Maven installed
2. Update the database configuration in `application.properties`:
   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/kodbanking
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```
3. Run the application:
   ```
   mvn spring-boot:run
   ```
4. Access the application at `http://localhost:8080`

## API Endpoints

- `GET /` - Home page
- `GET /register.html` - Registration page
- `GET /login.html` - Login page
- `GET /dashboard.html` - User dashboard
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Authenticate user and return JWT
- `GET /api/dashboard/balance` - Get user balance (requires authentication)
- `GET /api/dashboard/balance-cookie` - Get user balance using cookie (requires authentication)

## Security

- Passwords are encrypted using BCrypt
- JWT tokens are used for authentication
- Tokens are stored in the database for validation
- All authenticated endpoints require valid JWT tokens
- Tokens expire after 24 hours

## Frontend

- Responsive design with gradient backgrounds
- Registration form with validation
- Login form with validation
- Dashboard with balance checking
- Animated party popper effect when displaying balance
- Cookie-based authentication