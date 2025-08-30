# Catalog Sharing Backend

A Spring Boot backend for a B2B catalog protection and sharing application designed for Indian sellers.

## Overview

This application enables sellers to:
- Upload product catalogs to their own Google Drive
- Generate unique 6-character share codes for secure catalog access
- Share catalogs with buyers without exposing Google Drive access
- Track analytics and usage patterns
- Integrate with WhatsApp for easy sharing

## Key Features

### 🔐 Security
- Google OAuth2 integration for seller authentication
- Session-based access control with expiry
- Real-time watermarking with buyer information
- No direct Google Drive access for buyers

### 📱 Indian Market Optimized
- WhatsApp-friendly sharing links
- Simple 6-character code system
- Mobile-optimized viewing experience
- Support for Hindi/regional business names

### 📊 Analytics
- View tracking and analytics
- Unique device/buyer counting
- Page-wise access statistics
- Share code usage metrics

### 🛡️ Data Privacy
- Catalogs remain in seller's Google Drive
- Backend acts as secure proxy
- Watermarked content prevents unauthorized sharing
- Seller retains full control over catalog access

## Tech Stack

- **Framework**: Spring Boot 3.x
- **Security**: Spring Security + OAuth2
- **Database**: PostgreSQL + Liquibase migrations
- **File Processing**: Apache PDFBox for PDF manipulation
- **Image Processing**: Java ImageIO with watermarking
- **Authentication**: JWT tokens
- **API Integration**: Google Drive API v3

## Prerequisites

- Java 17 or higher
- PostgreSQL 12 or higher
- Google Cloud Project with Drive API enabled
- Maven 3.6 or higher

## Setup Instructions

### 1. Database Setup

```bash
# Create PostgreSQL database
createdb catalog_sharing

# Create user (optional)
createuser catalog_user
```

### 2. Google Cloud Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable Google Drive API
4. Create OAuth 2.0 credentials:
   - Application type: Web application
   - Authorized redirect URIs: `http://localhost:8080/api/auth/google/callback`
5. Note down Client ID and Client Secret

### 3. Environment Configuration

1. Copy `.env.example` to `.env`
2. Fill in your configuration:

```bash
DB_USERNAME=catalog_user
DB_PASSWORD=your_password
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
JWT_SECRET=your_jwt_secret_key
```

### 4. Running the Application

```bash
# Install dependencies
mvn clean install

# Run with development profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or run with production profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `GET /api/auth/google/url` - Get Google OAuth URL
- `POST /api/auth/google/callback` - Handle Google OAuth callback
- `POST /api/auth/refresh` - Refresh access token

### Catalog Management
- `POST /api/catalogs/upload` - Register catalog from Google Drive
- `GET /api/catalogs/list` - Get seller's catalogs
- `GET /api/catalogs/{id}` - Get specific catalog
- `DELETE /api/catalogs/{id}` - Remove catalog
- `PUT /api/catalogs/{id}/access` - Update catalog access

### Share Codes
- `POST /api/share/generate` - Create share code for catalog
- `POST /api/share/verify` - Verify code and create viewing session
- `GET /api/share/codes/{sellerId}` - List seller's share codes

### Catalog Viewing (Public)
- `GET /api/view/{sessionToken}/metadata` - Get catalog info
- `GET /api/view/{sessionToken}/page/{pageNum}` - Stream specific page

### Analytics
- `GET /api/analytics/catalog/{catalogId}` - View catalog analytics
- `GET /api/analytics/share-code/{code}` - Share code usage stats

## Database Schema

The application uses the following main entities:

- **Seller**: Business information and Google OAuth tokens
- **Catalog**: PDF/image catalog metadata and Drive file references
- **ShareCode**: 6-character codes with expiry and view limits
- **BuyerSession**: Temporary access sessions for buyers
- **AccessLog**: Detailed access tracking and analytics

## Security Features

### Watermarking
- Dynamic watermarks with buyer phone number
- Seller business name and timestamp
- "CONFIDENTIAL" marking
- Diagonal text overlay + border pattern

### Access Control
- Session-based authentication for buyers
- JWT tokens for sellers
- Automatic session expiry (24 hours)
- Share code view limits and expiry

### Data Protection
- No file storage on backend servers
- Stream-based content delivery
- Secure proxy pattern for Google Drive access
- Comprehensive access logging

## WhatsApp Integration

The application generates pre-formatted WhatsApp messages:

```
🛍️ *Business Name* has shared their product catalog with you!

📋 *Catalog:* Catalog Name
🔐 *Access Code:* ABC123

Click here to view: [View Catalog Link]

⚠️ This is a secure link. Please don't share the code with others.
```

## Monitoring and Health

- Spring Boot Actuator endpoints at `/actuator`
- Health check at `/actuator/health`
- Application metrics at `/actuator/metrics`
- Custom logging for security events

## Production Deployment

### Environment Variables
```bash
DATABASE_URL=jdbc:postgresql://your-db-host:5432/catalog_sharing
DB_USERNAME=production_user
DB_PASSWORD=secure_password
GOOGLE_CLIENT_ID=production_client_id
GOOGLE_CLIENT_SECRET=production_client_secret
GOOGLE_REDIRECT_URI=https://yourdomain.com/api/auth/google/callback
JWT_SECRET=production_jwt_secret
SPRING_PROFILES_ACTIVE=prod
```

### Build and Deploy
```bash
# Build JAR
mvn clean package -DskipTests

# Run production build
java -jar target/catalog-sharing-backend-1.0.0.jar
```

## Scheduled Tasks

The application includes automated cleanup tasks:

- **Hourly**: Cleanup expired share codes and buyer sessions
- **Daily**: Archive old access logs and generate reports

## Error Handling

Comprehensive error handling with:
- Custom exception classes
- Global exception handler
- Structured error responses
- Security-aware error messages (no sensitive data exposure)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## Support

For issues and questions:
- Check the API documentation
- Review error logs in `logs/catalog-sharing.log`
- Ensure Google Drive permissions are correctly configured
- Verify database connectivity and migrations

## License

This project is licensed under the MIT License.