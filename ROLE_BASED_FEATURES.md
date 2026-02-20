# Role-Based Features Documentation

## Overview

This application now supports two user roles with different feature access levels:

- **Normal User**: Limited to 15 warranty entries, no OCR access
- **Premium User**: Unlimited warranty entries, full OCR functionality

## User Roles

### Normal User (Default)
- **Entry Limit**: 15 warranty entries
- **OCR Access**: ❌ Not available
- **Features**: Basic warranty management
- **Cost**: Free

### Premium User
- **Entry Limit**: Unlimited warranty entries
- **OCR Access**: ✅ Full access
- **Features**: Advanced warranty management with OCR processing
- **Cost**: Subscription-based (implementation depends on business model)

## New API Endpoints

### User Role Management

#### Get User Role Information
```
GET /api/user-role/info
Authorization: Bearer <jwt_token>
```
Returns current user's role, feature access, and entry limits.

#### Check Entry Limit
```
GET /api/user-role/entry-limit
Authorization: Bearer <jwt_token>
```
Returns whether user can create more entries and remaining count.

#### Upgrade to Premium
```
POST /api/user-role/upgrade-to-premium
Authorization: Bearer <jwt_token>
```
Upgrades user to premium role.

#### Downgrade to Normal
```
POST /api/user-role/downgrade-to-normal
Authorization: Bearer <jwt_token>
```
Downgrades user to normal role.

#### Check Feature Access
```
GET /api/user-role/feature-access/{feature}
Authorization: Bearer <jwt_token>
```
Checks if user has access to specific features (ocr, unlimited_entries).

### Enhanced File Upload with OCR

#### Upload with OCR (Premium Users Only)
```
POST /api/files/upload-with-ocr
Authorization: Bearer <jwt_token>
Content-Type: multipart/form-data
```
Uploads file and processes with OCR if user has premium access.

### Enhanced Warranty Creation

#### Create Warranty with Role Validation
```
POST /api/warranties
Authorization: Bearer <jwt_token>
Content-Type: application/json
```
Creates warranty with automatic role-based entry limit validation.

## Role-Based Behavior

### Entry Limit Enforcement
- **Normal Users**: Cannot create more than 15 warranty entries
- **Premium Users**: Can create unlimited warranty entries
- **Error Response**: 403 Forbidden with `ENTRY_LIMIT_EXCEEDED` type

### OCR Feature Access
- **Normal Users**: File upload works but no OCR processing
- **Premium Users**: Full OCR processing for images and PDFs
- **Response**: Includes OCR results and processing status

## Implementation Details

### User Model Changes
- Replaced `List<String> roles` with `UserRole userRole` enum
- Added helper methods: `isPremiumUser()`, `isNormalUser()`, `getMaxEntries()`, `hasOcrAccess()`

### New Services
- **OcrService**: Handles OCR processing for premium users
- **UserRoleService**: Manages user roles and feature access
- **Enhanced FileUploadService**: Integrates OCR with role-based access

### Security
- Role-based access control implemented at service level
- JWT tokens include user role information
- Automatic role validation for premium features

## Error Handling

### Entry Limit Exceeded
```json
{
  "error": "Entry limit reached. Normal users can only have 15 entries. Upgrade to premium for unlimited entries.",
  "type": "ENTRY_LIMIT_EXCEEDED"
}
```

### OCR Access Denied
```json
{
  "ocrEnabled": false,
  "message": "File uploaded successfully. OCR feature requires premium subscription."
}
```

## Frontend Integration

### Role Information Display
Show user's current role, entry count, and upgrade options.

### Conditional Feature Rendering
- Hide OCR upload option for normal users
- Show entry limit warnings for normal users
- Display upgrade prompts when limits are reached

### Upgrade Flow
1. User reaches entry limit
2. Show upgrade prompt
3. Call upgrade endpoint
4. Refresh user role information
5. Enable premium features

## Configuration

### Default Role Assignment
- New users automatically assigned `NORMAL_USER` role
- Role can be changed via admin interface or upgrade flow

### Entry Limits
- Normal users: 15 entries (configurable in `UserRole` enum)
- Premium users: Unlimited (Integer.MAX_VALUE)

### OCR Support
- Supported formats: JPG, JPEG, PDF
- Processing: Google Cloud Vision API, AWS Textract, Tesseract (configurable)

## Testing

### Role Validation Tests
- Verify normal users cannot exceed entry limits
- Confirm premium users have unlimited access
- Test OCR access restrictions

### Feature Access Tests
- Normal user OCR access denied
- Premium user OCR access granted
- Role upgrade/downgrade functionality

## Future Enhancements

### Additional Roles
- **Admin**: Full system access
- **Enterprise**: Team management features
- **Trial**: Limited premium features for evaluation

### Advanced Features
- Role-based pricing tiers
- Feature usage analytics
- Automatic role assignment based on usage
- Team role management

## Migration Notes

### Existing Users
- Current users will be assigned `NORMAL_USER` role by default
- No data loss during migration
- Backward compatibility maintained

### Database Changes
- User collection updated with new role structure
- Existing role arrays can be migrated to new enum format
- No breaking changes to existing warranty data
