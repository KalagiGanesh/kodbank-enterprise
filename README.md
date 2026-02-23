# KodBank Enterprise

A modern banking application with AI-powered customer service chatbot built with Spring Boot.

## 🏦 Features

- **User Authentication**: Secure JWT-based authentication system
- **Banking Dashboard**: User account management and balance checking
- **KodAI Assistant**: AI-powered chatbot for banking inquiries
- **Responsive UI**: Modern, mobile-friendly interface
- **Role-based Access**: Customer and admin roles with proper authorization

## 🚀 Technologies Used

- **Backend**: Spring Boot 3.2.0
- **Security**: Spring Security with JWT
- **Database**: H2 (in-memory) for development
- **Frontend**: HTML5, CSS3, JavaScript
- **Build Tool**: Apache Maven 3.9.12

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/kod/banking/
│   │   ├── config/           # Security and JWT configuration
│   │   ├── controller/       # REST API controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── entity/          # JPA entities
│   │   ├── repository/      # Data access layer
│   │   ├── service/         # Business logic
│   │   └── util/            # Utility classes
│   └── resources/
│       ├── static/          # Frontend HTML/CSS/JS files
│       └── application.properties
```

## 🔧 Key Components

### Security Layer
- **JWT Authentication**: Stateless token-based authentication
- **Role-based Authorization**: Customer and admin access control
- **CSRF Protection**: Disabled for REST APIs
- **CORS Configuration**: Cross-origin resource sharing setup

### KodAI Chat System
- **AI Integration**: Banking-specific chat responses
- **Chat History**: Persistent conversation storage
- **Real-time Messaging**: Instant response handling

### User Management
- **Registration/Login**: Secure user onboarding
- **Balance Management**: Account balance tracking
- **Dashboard Views**: Multiple user interface options

## 🛠️ Setup Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/KalagiGanesh/kodbank-enterprise.git
   cd kodbank-enterprise
   ```

2. **Build the project**:
   ```bash
   mvn clean compile
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**:
   - Open browser at `http://localhost:8081`
   - Register a new account or login with existing credentials

## 🔐 Authentication Flow

1. User registers/login via `/api/auth/register` or `/api/auth/login`
2. Server returns JWT token upon successful authentication
3. Client stores token in localStorage
4. All subsequent API calls include `Authorization: Bearer <token>` header
5. Server validates token and grants access to protected resources

## 🎯 API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Banking Services
- `GET /api/user/balance` - Get account balance
- `GET /api/dashboard/balance` - Dashboard balance endpoint

### KodAI Chat
- `POST /api/kodai/chat` - Send message to AI assistant
- `GET /api/kodai/chat-history` - Retrieve chat history
- `DELETE /api/kodai/clear-chat` - Clear chat history

### Public Endpoints
- `GET /api/health` - Application health check
- Static files: HTML, CSS, JS assets

## 🐛 Recent Fixes

### HTTP 403 Forbidden Resolution
- **Issue**: Users getting 403 errors accessing `/dashboard/kodai` and `/api/kodai/chat`
- **Fix**: Updated SecurityConfig to allow authenticated users without strict role checks
- **Result**: All authenticated users can now access KodAI features

### JWT Token Storage Fix
- **Issue**: Token not properly stored/retrieved in localStorage
- **Fix**: Standardized token key to `"token"` across all frontend files
- **Result**: Consistent token handling between login and chat functionality

## 📱 Frontend Pages

- `/index.html` - Landing page
- `/login.html` - User login
- `/register.html` - User registration
- `/dashboard.html` - Main dashboard
- `/userdashboard.html` - User-specific dashboard
- `/dashboard-kodai.html` - KodAI chat interface
- `/test-dashboard.html` - Testing dashboard

## ⚙️ Configuration

### Application Properties
```properties
server.port=8081
spring.datasource.url=jdbc:h2:mem:testdb
jwt.secret=KodBankingSecretKeyForJWTTokenGenerationAndValidation
jwt.expiration=3600000
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is proprietary and confidential.

## 📞 Support

For issues or questions, please contact the development team.

---
*Built with ❤️ using Spring Boot and modern web technologies*