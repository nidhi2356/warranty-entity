# Personal Warranty and Bill Manager

A comprehensive Spring Boot application for managing personal warranties and bills with image attachments, reminders, and a dashboard. Now featuring **role-based access control** with premium features including **OCR processing**.

## Features

### Core Features
1. **User Registration & Login**
   - Email and password authentication
   - Google OAuth integration
   - JWT-based authentication
   - **NEW: Role-based access control (Normal/Premium)**
   - **NEW: Automatic role checking during login**

2. **Warranty Management**
   - Add warranties manually with product details
   - Track purchase date, expiry date, store name
   - Upload warranty images (JPG, PDF)
   - Search and filter warranties
   - Expiry date tracking and reminders
   - **NEW: Entry limits for normal users (15 entries)**
   - **NEW: Unlimited entries for premium users**

3. **Bill Management**
   - Add bills manually with payment details
   - Track due dates and payment status
   - Upload bill images (JPG, PDF)
   - Payment status tracking
   - Overdue bill notifications

4. **Dashboard**
   - Overview of warranties and bills
   - Expiring warranties countdown
   - Due bills and overdue amounts
   - Quick statistics and summaries

5. **Reminders & Notifications**
   - Email reminders for expiring warranties
   - Bill due date notifications
   - Overdue bill alerts
   - Configurable reminder thresholds

6. **File Management**
   - Secure file uploads
   - Support for JPG and PDF formats
   - File viewing and download capabilities
   - Automatic file cleanup
   - **NEW: OCR processing for premium users**

### Premium Features (Premium Users Only)
- **Unlimited Warranty Entries**: No 15-entry limit
- **OCR Processing**: Extract text from warranty documents automatically
- **Advanced Document Processing**: Support for complex warranty formats
- **Priority Support**: Enhanced customer service access

## User Roles

### Normal User (Free)
- Limited to 15 warranty entries
- Basic warranty management features
- Standard file upload capabilities
- No OCR processing

### Premium User (Subscription)
- Unlimited warranty entries
- Full OCR functionality for images and PDFs
- Advanced document processing
- Enhanced feature access

## Technology Stack

- **Backend**: Spring Boot 3.5.4
- **Database**: MongoDB
- **Security**: Spring Security with JWT
- **File Storage**: Local file system
- **Email**: Spring Mail (SMTP)
- **OCR**: Configurable OCR services (Google Cloud Vision, AWS Textract, Tesseract)
- **Java Version**: 21

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- MongoDB 6.0+
- SMTP email server (Gmail recommended for testing)

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd warranty-bill-manager
```

### 2. Configure MongoDB
- Install and start MongoDB
- Create a database named `warranty_manager`
- The application will automatically create collections

### 3. Configure Application Properties
Edit `src/main/resources/application.properties`:

```properties
# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/warranty_manager

# JWT Configuration
jwt.secret=your-very-long-and-secure-secret-key-here
jwt.expiration=86400000

# File Upload Configuration
file.upload.path=uploads/

# Email Configuration (Gmail SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

**Note**: For Gmail, you'll need to:
1. Enable 2-factor authentication
2. Generate an App Password
3. Use the App Password in the configuration

### 4. Build and Run
```bash
# Clean and build
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login with role checking
- `POST /api/auth/google` - Google OAuth authentication
- `GET /api/auth/profile` - Get user profile with role information
- `GET /api/auth/validate` - Validate authentication and get role info

### User Role Management
- `GET /api/user-role/info` - Get user role information
- `GET /api/user-role/entry-limit` - Check entry limits
- `POST /api/user-role/upgrade-to-premium` - Upgrade to premium
- `POST /api/user-role/downgrade-to-normal` - Downgrade to normal
- `GET /api/user-role/feature-access/{feature}` - Check feature access

### Warranties
- `GET /api/warranties` - Get user warranties
- `POST /api/warranties` - Create warranty (with role validation)
- `PUT /api/warranties/{id}` - Update warranty
- `DELETE /api/warranties/{id}` - Delete warranty
- `GET /api/warranties/expiring` - Get expiring warranties
- `GET /api/warranties/expired` - Get expired warranties
- `GET /api/warranties/search` - Search warranties
- `POST /api/warranties/{id}/images` - Add image to warranty

### Bills
- `GET /api/bills` - Get user bills
- `POST /api/bills` - Create bill
- `PUT /api/bills/{id}` - Update bill
- `DELETE /api/bills/{id}` - Delete bill
- `GET /api/bills/due` - Get due bills
- `GET /api/bills/overdue` - Get overdue bills
- `GET /api/bills/status/{status}` - Get bills by status
- `GET /api/bills/search` - Search bills
- `POST /api/bills/{id}/pay` - Mark bill as paid
- `POST /api/bills/{id}/images` - Add image to bill

### Dashboard
- `GET /api/dashboard` - Get dashboard data
- `GET /api/dashboard/warranties/summary` - Get warranty summary
- `GET /api/dashboard/bills/summary` - Get bill summary

### File Management
- `POST /api/files/upload` - Upload file
- `POST /api/files/upload-with-ocr` - Upload with OCR (Premium users only)
- `GET /api/files/download/{filename}` - Download file
- `GET /api/files/view/{filename}` - View file
- `DELETE /api/files/{filename}` - Delete file

## Data Models

### User
- Email, password, first name, last name
- Google ID for OAuth
- **NEW: UserRole enum (NORMAL_USER, PREMIUM_USER)**
- Creation and last login timestamps

### Warranty
- Product name, store name, purchase date, expiry date
- Description, category, purchase price, serial number
- Image URLs, notes, active status

### Bill
- Bill number, store name, category, bill date, due date
- Amount, currency, payment status
- Image URLs, notes, active status

## Security Features

- JWT-based authentication
- Password encryption with BCrypt
- **NEW: Role-based access control**
- **NEW: Feature-level security validation**
- **NEW: Automatic role checking during login**
- CORS configuration
- Input validation and sanitization

## Scheduled Tasks

- Daily warranty expiry reminders (9 AM)
- Daily bill due date reminders (9 AM)
- Automatic email notifications

## File Upload Support

- **Supported Formats**: JPG, JPEG, PDF
- **Maximum Size**: 10MB per file
- **Storage**: Local file system with unique naming
- **Security**: File type validation and size limits
- **NEW: OCR Processing**: Premium users can extract text from documents

## OCR Features (Premium Users Only)

### Supported Document Types
- **Images**: JPG, JPEG formats
- **Documents**: PDF files
- **Processing**: Text extraction and structured data parsing

### OCR Services (Configurable)
- Google Cloud Vision API
- AWS Textract
- Tesseract OCR (Open Source)
- Azure Computer Vision

### OCR Output
- Extracted text with confidence scores
- Structured warranty data (product name, store, dates)
- File metadata and processing status

## Authentication Flow

### Login Process
1. **User submits email and password**
2. **System validates credentials** using Spring Security
3. **User role is retrieved** from database
4. **JWT token is generated** with embedded role information
5. **Response includes role details** and available features

### Role-Based Access
- **Normal users** see basic features and entry limits
- **Premium users** see all features including OCR
- **Features are automatically shown** based on user role
- **Entry limits are enforced** at service level

For detailed authentication flow information, see [AUTHENTICATION_FLOW.md](AUTHENTICATION_FLOW.md).

## Testing

Run tests with:
```bash
mvn test
```

## Deployment

### Production Considerations
1. Change JWT secret to a strong, unique key
2. Configure production MongoDB instance
3. Set up proper email service
4. Configure file storage (consider cloud storage)
5. Set up proper logging and monitoring
6. Configure HTTPS
7. Set up backup and recovery procedures

### Docker Support
```bash
# Build Docker image
docker build -t warranty-manager .

# Run container
docker run -p 8080:8080 warranty-manager
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please create an issue in the repository.

## Roadmap

- [x] **Role-based access control**
- [x] **OCR processing for premium users**
- [x] **Entry limit management**
- [x] **Enhanced authentication flow**
- [ ] Mobile app support
- [ ] Advanced analytics and reporting
- [ ] Integration with online stores
- [ ] Multi-language support
- [ ] Cloud storage integration
- [ ] Advanced reminder system
- [ ] Export functionality
- [ ] API rate limiting
- [ ] Webhook support
- [ ] Advanced search and filtering

## Documentation

For detailed information about the new role-based features, see [ROLE_BASED_FEATURES.md](ROLE_BASED_FEATURES.md).

For detailed information about the authentication flow, see [AUTHENTICATION_FLOW.md](AUTHENTICATION_FLOW.md).
