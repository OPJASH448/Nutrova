# Nutrova Authentication System

A professional full-stack authentication system with JWT tokens, built with Spring Boot and Angular.

## Features

✅ **Secure JWT Authentication**
- JWT token generation and validation
- BCrypt password hashing
- Token-based session management

✅ **Modern UI/UX**
- Professional login and signup pages
- Responsive design with Tailwind CSS
- Form validation and error handling
- Password visibility toggle

✅ **MongoDB Integration**
- User data stored in MongoDB Atlas
- Unique username and email validation
- Timestamp tracking for user activity

✅ **Protected Routes**
- Route guards for authenticated pages
- HTTP interceptors for JWT headers
- Automatic token management

## Tech Stack

### Backend
- **Spring Boot 4.0.1** - Java framework
- **Spring Security** - Authentication & authorization
- **MongoDB** - NoSQL database
- **JWT (JJWT 0.12.5)** - Token generation
- **BCrypt** - Password hashing
- **Lombok** - Reduce boilerplate code

### Frontend
- **Angular 21** - Frontend framework
- **TypeScript** - Type-safe JavaScript
- **Tailwind CSS 3** - Utility-first CSS
- **RxJS** - Reactive programming

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Node.js 18 or higher
- MongoDB Atlas account

### Backend Setup

1. **Configure MongoDB**
   - Update `backend/.env` with your MongoDB URI:
     ```
     MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/Nutrova
     ```

2. **Update JWT Secret**
   - Edit `backend/src/main/resources/application.properties`:
     ```properties
     jwt.secret=your-very-long-and-secure-secret-key-at-least-256-bits
     jwt.expiration=86400000
     ```

3. **Build and Run**
   ```powershell
   cd backend
   .\mvnw.cmd clean install
   .\mvnw.cmd spring-boot:run
   ```
   
   Backend will run on `http://localhost:8080`

4. **(Optional) Enable Gemini AI**
   - Create a Gemini API key in Google AI Studio.
   - Put it in `backend/.env` (recommended) or your shell environment:
     ```
     GEMINI_API_KEY=your_api_key_here
     ```
   - The backend exposes:
     - `POST /api/ai/generate` (body: `{ "prompt": "..." }`)
     - `GET /api/ai/health`

### Frontend Setup

1. **Install Dependencies**
   ```powershell
   cd frontend
   npm install
   ```

2. **Run Development Server**
   ```powershell
   npm start
   ```
   
   Frontend will run on `http://localhost:4200`

## API Endpoints

### Authentication

#### Sign Up
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "message": "User registered successfully!",
  "success": true,
  "user": {
    "id": "507f1f77bcf86cd799439011",
    "username": "johndoe",
    "email": "john@example.com",
    "createdAt": "2026-01-12T10:30:00"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "johndoe",
  "password": "password123"
}
```

**Response:**
```json
{
  "message": "Login successful!",
  "success": true,
  "user": {
    "id": "507f1f77bcf86cd799439011",
    "username": "johndoe",
    "email": "john@example.com",
    "createdAt": "2026-01-12T10:30:00"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## How It Works

### Registration Flow
1. User fills signup form with username, email, and password
2. Frontend validates form and sends request to `/api/auth/signup`
3. Backend validates unique username/email
4. Password is hashed using BCrypt
5. User saved to MongoDB
6. JWT token generated with user details
7. Token and user data returned to frontend
8. Token stored in localStorage
9. User redirected to dashboard

### Login Flow
1. User enters username/email and password
2. Frontend sends request to `/api/auth/login`
3. Backend finds user in MongoDB
4. Password validated using BCrypt.matches()
5. JWT token generated if credentials valid
6. Token and user data returned to frontend
7. Token stored in localStorage
8. User redirected to dashboard

### Protected Routes
1. HTTP interceptor adds `Authorization: Bearer <token>` header
2. Auth guard checks if token exists before allowing route access
3. Backend validates JWT signature and expiration
4. Request processed if token valid

## Security Features

- **Password Hashing**: BCrypt with automatic salt generation
- **JWT Security**: 256-bit secret key with HMAC-SHA256
- **Token Expiration**: 24-hour token lifetime
- **CORS Protection**: Only `http://localhost:4200` allowed
- **Input Validation**: Backend validates all user inputs
- **Stateless Sessions**: No server-side session storage

## Project Structure

```
Nutrova/
├── backend/
│   ├── src/main/java/com/nutrova/backend/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java          # Spring Security config
│   │   │   └── MongoUriStartupLogger.java
│   │   ├── controller/
│   │   │   └── AuthController.java          # REST endpoints
│   │   ├── dto/
│   │   │   ├── AuthResponse.java
│   │   │   ├── LoginRequest.java
│   │   │   ├── SignupRequest.java
│   │   │   └── UserResponse.java
│   │   ├── model/
│   │   │   └── User.java                    # MongoDB entity
│   │   ├── repository/
│   │   │   └── UserRepository.java          # MongoDB repository
│   │   ├── security/
│   │   │   └── JwtUtil.java                 # JWT utility
│   │   └── service/
│   │       └── AuthService.java             # Business logic
│   └── src/main/resources/
│       └── application.properties           # Config
├── frontend/
│   └── src/app/
│       ├── guards/
│       │   └── auth.guard.ts                # Route protection
│       ├── interceptors/
│       │   └── auth.interceptor.ts          # JWT interceptor
│       ├── services/
│       │   └── auth.service.ts              # Auth service
│       ├── login/                           # Login component
│       ├── signup/                          # Signup component
│       └── dashboard/                       # Dashboard component
```

## Testing

### Test User Registration
1. Navigate to `http://localhost:4200/signup`
2. Enter username, email, and password
3. Click "Create Account"
4. You should be redirected to dashboard

### Test Login
1. Navigate to `http://localhost:4200/login`
2. Enter your credentials
3. Click "Sign In"
4. You should be redirected to dashboard

### Verify MongoDB Storage
1. Login to MongoDB Atlas
2. Browse Collections → users
3. Verify user document exists with hashed password

### Test JWT Token
1. Open browser DevTools → Application → Local Storage
2. Verify `token` key exists
3. Copy token value
4. Decode at https://jwt.io
5. Verify payload contains userId, username, email

## Troubleshooting

### Backend Issues

**MongoDB Connection Error**
- Verify MongoDB URI in `.env` file
- Check network access in MongoDB Atlas
- Whitelist your IP address

**JWT Errors**
- Ensure secret key is at least 256 bits (43+ characters)
- Check token expiration time
- Verify JJWT dependencies in pom.xml

### Frontend Issues

**CORS Errors**
- Verify backend CORS configuration allows `http://localhost:4200`
- Check SecurityConfig.java corsConfigurationSource()

**Routing Issues**
- Ensure all components are properly imported
- Check app.routes.ts configuration
- Verify auth guard is applied correctly

## Next Steps

- [ ] Add email verification
- [ ] Implement password reset
- [ ] Add refresh tokens
- [ ] Create user profile page
- [ ] Add role-based access control
- [ ] Implement logout on all devices
- [ ] Add rate limiting
- [ ] Setup production environment

## License

MIT License

## Author

Nutrova Development Team
