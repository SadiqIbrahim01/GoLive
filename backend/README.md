# 🔴 GoLive - Live Streaming Platform Backend

A production-ready Spring Boot backend for a live streaming platform with real-time features, payment processing, and professional email notifications.

---

## 🚀 Features

### Core Platform
- **User Management** - Registration, authentication, JWT tokens
- **Live Streaming** - WebSocket-based real-time streaming
- **Social Features** - Follow/unfollow, notifications
- **Clips System** - Create and share stream highlights
- **Categories** - Organized content discovery

### Professional Features (Sprint 1 & 2)
- ✅ **Email System** - 7 professional HTML email templates via SendGrid
- ✅ **Payment Processing** - Stripe integration with webhooks and refunds
- ✅ **Transaction Audit** - Complete payment history and earnings tracking
- ✅ **Rate Limiting** - Protect against abuse (60 req/min general, 10 req/min auth)
- ✅ **Security Headers** - CSP, HSTS, XSS protection
- ✅ **Error Handling** - Standardized error responses
- ✅ **Input Validation** - Comprehensive validation on all endpoints

---

## 🛠️ Tech Stack

**Framework:** Spring Boot 3.5.10  
**Language:** Java 21  
**Database:** PostgreSQL 18.1  
**Migration:** Flyway  
**Security:** Spring Security + JWT  
**Real-time:** WebSocket (STOMP)  
**Email:** SendGrid SMTP  
**Payments:** Stripe API  
**Build Tool:** Maven

---

## 📦 Project Structure (Not complete)

```
backend/
├── src/main/java/com/golive/backend/
│   ├── config/          # Configuration classes
│   │   ├── SecurityConfig.java
│   │   ├── WebSocketConfig.java
│   │   └── StripeConfig.java
│   ├── controller/      # REST API endpoints
│   │   ├── AuthController.java
│   │   ├── StreamController.java
│   │   ├── PaymentController.java
│   │   └── EmailTestController.java
│   ├── domain/          # Entity models
│   │   ├── User.java
│   │   ├── Stream.java
│   │   ├── payment/
│   │   │   ├── Transaction.java
│   │   │   ├── TransactionType.java
│   │   │   └── TransactionStatus.java
│   ├── dto/             # Data Transfer Objects
│   ├── exception/       # Custom exceptions
│   │   └── GlobalExceptionHandler.java
│   ├── repository/      # JPA repositories
│   ├── security/        # Security filters
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── RateLimitingFilter.java
│   │   └── SecurityHeadersFilter.java
│   └── service/         # Business logic
│       ├── EmailService.java
│       ├── EmailTemplateService.java
│       └── StripeService.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/    # Flyway migrations (21 total)
└── pom.xml
```

---

## 🔧 Setup & Installation

### Prerequisites
- Java 21+
- PostgreSQL 18+
- Maven 3.8+
- SendGrid account (free tier)
- Stripe account (test mode)

### 1. Clone Repository
```bash
git clone https://github.com/YOUR_USERNAME/golive-backend.git
cd golive-backend/backend
```

### 2. Database Setup
```sql
CREATE DATABASE golive_platform;
```

### 3. Configure Environment
Copy `.env.template` to `.env` and fill in your values:
```bash
cp .env.template .env
```

**Edit `.env` with your credentials:**
- Database connection
- JWT secret (256-bit random string)
- SendGrid API key
- Stripe API keys

### 4. Update application.properties
Replace placeholder values with your environment variables or actual values.

⚠️ **IMPORTANT:** Never commit `application.properties` with real secrets!

### 5. Run Flyway Migrations
```bash
mvn flyway:migrate
```

### 6. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

**Server starts on:** http://localhost:8080

---

## 📧 Email System

### Email Types
1. **Welcome Email** - New user onboarding
2. **Email Verification** - Account confirmation
3. **Password Reset** - Security update
4. **Password Changed** - Security confirmation
5. **New Follower** - Social notification
6. **Subscription Received** - Monetization alert
7. **Donation Received** - Monetization alert
8. **Stream Live** - Follower notification

### Configuration
```properties
spring.mail.host=smtp.sendgrid.net
spring.mail.port=587
spring.mail.username=apikey
spring.mail.password=YOUR_SENDGRID_API_KEY
```

### Testing
```bash
POST /api/v1/test/email/welcome
{
  "to": "user@example.com",
  "username": "TestUser"
}
```

---

## 💳 Payment System

### Features
- Payment intent creation
- Webhook event handling
- Transaction audit trail
- Refund processing
- Earnings tracking

### Endpoints

**Create Payment Intent:**
```bash
POST /api/v1/payments/create-intent
Authorization: Bearer <JWT_TOKEN>
{
  "amount": 50.00,
  "type": "DONATION",
  "description": "Support the streamer"
}
```

**Get Earnings:**
```bash
GET /api/v1/payments/earnings
Authorization: Bearer <JWT_TOKEN>
```

**Request Refund:**
```bash
POST /api/v1/payments/transactions/{id}/refund
Authorization: Bearer <JWT_TOKEN>
```

### Stripe Webhook Setup

**Local Testing (Stripe CLI):**
```bash
stripe listen --forward-to localhost:8080/api/v1/webhooks/stripe
```

**Production:**
Add webhook endpoint in Stripe Dashboard:
- URL: `https://yourdomain.com/api/v1/webhooks/stripe`
- Events: `payment_intent.*`, `charge.refunded`

---

## 🔒 Security Features

### Rate Limiting
- General endpoints: 60 requests/minute
- Auth endpoints: 10 requests/minute
- IP-based tracking

### Security Headers
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `X-XSS-Protection: 1; mode=block`
- `Strict-Transport-Security: max-age=31536000`
- `Content-Security-Policy: default-src 'self'`

### Input Validation
- Username: 3-30 chars, alphanumeric + underscore
- Email: Valid format
- Password: 8+ chars, uppercase, lowercase, digit
- All DTOs validated with Bean Validation

---

## 📡 API Endpoints

### Authentication
- `POST /api/v1/auth/register` - User registration
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/refresh` - Refresh token
- `POST /api/v1/auth/logout` - User logout

### Streams
- `GET /api/v1/streams` - List all streams
- `GET /api/v1/streams/{id}` - Get stream details
- `POST /api/v1/streams` - Start stream
- `PUT /api/v1/streams/{id}` - Update stream
- `DELETE /api/v1/streams/{id}` - End stream

### Social
- `POST /api/v1/users/{id}/follow` - Follow user
- `DELETE /api/v1/users/{id}/follow` - Unfollow user
- `GET /api/v1/users/{id}/followers` - Get followers

### Payments
- `POST /api/v1/payments/create-intent` - Create payment
- `GET /api/v1/payments/transactions` - Transaction history
- `POST /api/v1/payments/transactions/{id}/refund` - Refund
- `GET /api/v1/payments/earnings` - Get earnings

### Webhooks
- `POST /api/v1/webhooks/stripe` - Stripe events

---

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Test Email System
Use the test endpoints:
```bash
POST /api/v1/test/email/welcome
POST /api/v1/test/email/password-reset
POST /api/v1/test/email/new-follower
```

### Test Payment System
```bash
# 1. Create payment intent
POST /api/v1/payments/create-intent

# 2. Confirm with test token
POST /api/v1/test/payments/confirm/{paymentIntentId}

# 3. Check earnings
GET /api/v1/payments/earnings
```

**Stripe Test Tokens:**
- Success: `pm_card_visa`
- Decline: `pm_card_chargeDeclined`
- Auth required: `pm_card_authenticationRequired`

---

## 📊 Database Schema

### Core Tables
- `users` - User accounts
- `streams` - Live streams
- `followers` - Social relationships
- `clips` - Stream highlights
- `categories` - Content organization
- `transactions` - Payment records (Sprint 2)

### Migrations
21 Flyway migrations manage schema evolution.

**Latest migration (V21):** Creates transactions table for payment tracking.

---

## 🚀 Deployment

### Environment Variables
Move all secrets from `application.properties` to environment variables:
```bash
export DB_PASSWORD=your_password
export JWT_SECRET=your_secret
export STRIPE_API_KEY=your_key
export SENDGRID_API_KEY=your_key
```

### Build JAR
```bash
mvn clean package -DskipTests
```

### Run JAR
```bash
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

### Docker (TODO - Sprint 4)
```bash
docker build -t golive-backend .
docker run -p 8080:8080 golive-backend
```

---

## 📈 Performance

- **Startup Time:** ~24 seconds
- **Connection Pool:** HikariCP (fast, production-ready)
- **Rate Limiting:** In-memory (60 req/min)
- **Email:** Async sending (non-blocking)

---

## 🛣️ Roadmap

### Completed ✅
- Sprint 1: Professional Polish (Email, Security, Error Handling)
- Sprint 2: Payment & Monetization (Stripe, Transactions, Refunds)

### In Progress 🔨
- Sprint 4: Production Readiness (Logging, Health Checks, API Docs)

### Planned 📋
- Sprint 3: Streaming Quality (Adaptive bitrate, Transcoding)
- Sprint 5: Advanced Features (Analytics, Recommendations)
- Sprint 6: Mobile API Optimization

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

---

## 📝 License

This project is licensed under the MIT License.

---

## 📧 Contact

**Project:** GoLive - Live Streaming Platform  
**Version:** 0.2.0 (Sprint 1 & 2 Complete)  
**Status:** 🟢 Active Development

---

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- SendGrid for reliable email delivery
- Stripe for secure payment processing
- PostgreSQL for robust database
- All open-source contributors

---

**Built with ❤️ and ☕ by the GoLive Team**