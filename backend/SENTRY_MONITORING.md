# SENTRY MONITORING GUIDE

**Last Updated:** February 23, 2026  
**Version:** 1.0.0  
**Status:** ✅ IMPLEMENTED

---

## 📖 OVERVIEW

Sentry is our error tracking and performance monitoring solution. It automatically captures:
- Runtime exceptions
- Unhandled errors
- Performance issues
- Custom events
- User context
- Request details

**Benefits:**
- Know when production errors occur (real-time alerts)
- Full stack traces for debugging
- Error frequency and impact tracking
- Performance bottleneck identification
- User-specific error context

---

## 🚀 QUICK START

### 1. Sign Up for Sentry

**Free Tier:** 50,000 errors/month
**URL:** https://sentry.io/signup/

**Steps:**
1. Create account
2. Create new project
    - Platform: **Spring Boot**
    - Project name: **golive-backend**
    - Alert frequency: **On every new issue**
3. Copy your DSN (looks like: `https://xxx@yyy.ingest.sentry.io/zzz`)

---

### 2. Configure Application

**File:** `application.properties`

**Add:**
```properties
# Sentry Error Tracking
sentry.enabled=true
sentry.dsn=https://YOUR_KEY@YOUR_PROJECT.ingest.sentry.io/YOUR_ID
sentry.environment=development
sentry.traces-sample-rate=1.0
sentry.send-default-pii=false
sentry.debug=true
```

**Replace `YOUR_KEY`, `YOUR_PROJECT`, and `YOUR_ID` with your actual values!**

---

### 3. Restart Application

```bash
mvn spring-boot:run
```

**Expected console output:**
```
✅ Sentry initialized successfully
   Environment: development
   Application: GoLive
   Traces Sample Rate: 100.0%
```

---

## 🧪 TESTING SENTRY

### Test Endpoints Available

All test endpoints are prefixed with `/api/v1/test/sentry/`

#### 1. Check Sentry Status
```bash
GET /api/v1/test/sentry/status
```

**Expected response:**
```json
{
  "enabled": true,
  "status": "✅ Active",
  "message": "Sentry is properly configured and capturing errors"
}
```

---

#### 2. Test Basic Error Capture
```bash
GET /api/v1/test/sentry/error
```

**What happens:**
- Throws `RuntimeException`
- Error captured by Sentry
- Appears in Sentry dashboard within seconds

**Verify:**
1. Check Sentry dashboard (https://sentry.io)
2. Look for issue: "Test error: Sentry integration validation"
3. Click to see full stack trace

---

#### 3. Test Error with Custom Context
```bash
GET /api/v1/test/sentry/error-with-context
```

**What happens:**
- Adds custom tags: `test_type`, `feature`
- Adds custom data: `custom_data`, `test_id`
- Throws error

**Verify:**
- Open error in Sentry
- Check "Tags" section for custom tags
- Check "Additional Data" for custom fields

---

#### 4. Test Warning Logs
```bash
GET /api/v1/test/sentry/warning
```

**What happens:**
- Logs warning message
- Captured if `minimumEventLevel` ≤ WARN

**Verify:**
- Check Sentry for warning-level issue

---

#### 5. Test Custom Messages
```bash
GET /api/v1/test/sentry/custom-message
```

**What happens:**
- Sends custom message to Sentry
- Level: INFO

**Verify:**
- Check Sentry for custom message issue

---

#### 6. Test Error with User Context
```bash
GET /api/v1/test/sentry/error-with-user
Authorization: Bearer YOUR_JWT_TOKEN
```

**What happens:**
- Captures authenticated user info
- Attaches user ID, username, email to error

**Verify:**
- Open error in Sentry
- Check "User" section for user details

---

#### 7. Test Breadcrumbs
```bash
GET /api/v1/test/sentry/error-with-breadcrumbs
```

**What happens:**
- Adds breadcrumb trail (sequence of events)
- Throws error

**Verify:**
- Open error in Sentry
- Check "Breadcrumbs" section
- See trail: Dashboard → Settings → Profile → Validation

---

#### 8. Test Exception Chain
```bash
GET /api/v1/test/sentry/error-with-cause
```

**What happens:**
- Inner exception wrapped in outer exception
- Full exception chain captured

**Verify:**
- Open error in Sentry
- See both "Outer exception" and "Inner exception"
- Full stack trace for both

---

#### 9. Test Performance Monitoring
```bash
GET /api/v1/test/sentry/slow-operation
```

**What happens:**
- Creates performance transaction
- Simulates slow operation (2 seconds)
- Captured in performance monitoring

**Verify:**
- Go to "Performance" tab in Sentry
- Find transaction: `slow_operation`
- See duration: ~2000ms

---

#### 10. Test Different Severity Levels
```bash
GET /api/v1/test/sentry/levels/error
GET /api/v1/test/sentry/levels/warning
GET /api/v1/test/sentry/levels/info
GET /api/v1/test/sentry/levels/debug
```

**What happens:**
- Sends messages with different severity levels

**Verify:**
- Check Sentry dashboard
- See issues with different severity levels

---

## 📊 SENTRY DASHBOARD OVERVIEW

### Main Sections

#### 1. Issues
**URL:** `https://sentry.io/organizations/YOUR_ORG/issues/`

**Shows:**
- All captured errors
- Error frequency
- First seen / Last seen
- Number of users affected
- Error trend graph

---

#### 2. Performance
**URL:** `https://sentry.io/organizations/YOUR_ORG/performance/`

**Shows:**
- Transaction traces
- Slow endpoints
- Database queries
- HTTP requests
- Performance trends

---

#### 3. Releases
**URL:** `https://sentry.io/organizations/YOUR_ORG/releases/`

**Shows:**
- Deployed versions
- New errors introduced
- Regression detection
- Deployment health

---

## 🔧 CONFIGURATION OPTIONS

### Environment-Specific Settings

#### Development
```properties
sentry.enabled=true
sentry.environment=development
sentry.debug=true
sentry.traces-sample-rate=1.0
```

**Captures everything for debugging**

---

#### Production
```properties
sentry.enabled=true
sentry.environment=production
sentry.debug=false
sentry.traces-sample-rate=0.1
```

**Optimized for performance (10% sampling)**

---

### Sampling Rates

**traces-sample-rate:**
- `1.0` = 100% of transactions captured
- `0.5` = 50% of transactions captured
- `0.1` = 10% of transactions captured

**Recommendation:**
- Development: `1.0` (capture everything)
- Staging: `0.5` (capture half)
- Production: `0.1` (capture 10% - reduces overhead)

---

### Sensitive Data Protection

**Automatic Redaction:**
Sentry configuration automatically redacts:
- `Authorization` headers
- `Cookie` headers
- `X-API-Key` headers
- Query parameters containing "password"

**Custom Redaction:**
Add more in `SentryConfig.java` → `configureFilters()` → `setBeforeSend()`

---

## 📧 ALERTS CONFIGURATION

### Email Alerts

**Setup:**
1. Go to **Settings** → **Alerts**
2. Create new alert rule:
    - **Trigger:** New issue
    - **Frequency:** Immediately
    - **Send to:** Your email
3. Save

**You'll receive:**
- Email when new error occurs
- Link to Sentry issue
- Stack trace preview
- Affected users count

---

### Slack Integration

**Setup:**
1. Go to **Settings** → **Integrations**
2. Find **Slack**
3. Click **Add to Slack**
4. Select channel (e.g., `#backend-errors`)
5. Configure alert rules

**Benefits:**
- Team notifications
- Faster response time
- Collaborative debugging

---
