# Authentication Flow with Role-Based Features

## Overview

This document explains how the authentication system now works with role-based access control, ensuring that users' roles are properly checked during login and their respective features are shown based on their role.

## Authentication Flow

### 1. User Login Process

#### Step 1: Login Request
```
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "userpassword"
}
```

#### Step 2: Authentication Validation
1. **Email/Password Validation**: System validates user credentials using Spring Security's `AuthenticationManager`
2. **Database Lookup**: After successful authentication, system fetches the latest user information from database
3. **Role Retrieval**: User's current role (NORMAL_USER or PREMIUM_USER) is retrieved
4. **JWT Token Generation**: Token is generated with embedded role information

#### Step 3: Response with Role Information
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": "user123",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "NORMAL_USER",
  "isPremium": false,
  "maxEntries": 15,
  "hasOcrAccess": false,
  "message": "Login successful",
  "loginTime": "2024-01-15T10:30:00",
  "features": {
    "ocrEnabled": false,
    "unlimitedEntries": false,
    "entryLimit": 15,
    "canCreateEntries": true,
    "premiumFeatures": false
  }
}
```

### 2. JWT Token Structure

The JWT token now contains comprehensive user information:

```json
{
  "sub": "user@example.com",
  "iat": 1705312200,
  "exp": 1705398600,
  "role": "NORMAL_USER",
  "isPremium": false,
  "maxEntries": 15,
  "hasOcrAccess": false,
  "userId": "user123",
  "firstName": "John",
  "lastName": "Doe"
}
```

### 3. Role-Based Feature Access

#### Normal User Features
- **Entry Limit**: 15 warranty entries
- **OCR Access**: ❌ Not available
- **File Upload**: Basic upload without OCR processing
- **Warranty Management**: Standard features

#### Premium User Features
- **Entry Limit**: Unlimited warranty entries
- **OCR Access**: ✅ Full access
- **File Upload**: Advanced upload with OCR processing
- **Warranty Management**: Enhanced features

### 4. API Endpoints for Role Management

#### Get User Profile
```
GET /api/auth/profile
Authorization: Bearer <jwt_token>
```
Returns current user's complete profile including role information.

#### Validate Authentication
```
GET /api/auth/validate
Authorization: Bearer <jwt_token>
```
Validates if user is still authenticated and returns role information.

#### Check Entry Limits
```
GET /api/user-role/entry-limit
Authorization: Bearer <jwt_token>
```
Returns whether user can create more warranty entries.

#### Upgrade/Downgrade Role
```
POST /api/user-role/upgrade-to-premium
POST /api/user-role/downgrade-to-normal
Authorization: Bearer <jwt_token>
```

## Implementation Details

### 1. CustomUserDetailsService

This service loads user details from the database and includes role information:

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        return User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + user.getUserRole().getRoleName())
                ))
                .build();
    }
}
```

### 2. Enhanced JWT Token Generation

JWT tokens now include role information:

```java
public String generateToken(User user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", user.getUserRole().getRoleName());
    claims.put("isPremium", user.isPremiumUser());
    claims.put("maxEntries", user.getMaxEntries());
    claims.put("hasOcrAccess", user.hasOcrAccess());
    claims.put("userId", user.getId());
    claims.put("firstName", user.getFirstName());
    claims.put("lastName", user.getLastName());
    
    return createToken(claims, user.getEmail());
}
```

### 3. Role Validation in Services

All premium features now check user roles:

```java
public Map<String, Object> uploadFileWithOcr(MultipartFile file, String userEmail) {
    User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
    
    // Check if user has OCR access
    if (!user.hasOcrAccess()) {
        return Map.of(
            "ocrEnabled", false,
            "message", "OCR feature requires premium subscription."
        );
    }
    
    // Process OCR for premium users
    // ... OCR processing logic
}
```

## Frontend Integration

### 1. Login Response Handling

```javascript
const handleLogin = async (credentials) => {
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials)
    });
    
    const loginData = await response.json();
    
    // Store token and user information
    localStorage.setItem('token', loginData.token);
    localStorage.setItem('userRole', loginData.role);
    localStorage.setItem('isPremium', loginData.isPremium);
    localStorage.setItem('maxEntries', loginData.maxEntries);
    localStorage.setItem('hasOcrAccess', loginData.hasOcrAccess);
    
    // Show appropriate features based on role
    if (loginData.isPremium) {
      showPremiumFeatures();
    } else {
      showNormalFeatures();
    }
    
  } catch (error) {
    console.error('Login failed:', error);
  }
};
```

### 2. Conditional Feature Rendering

```javascript
const renderFeatures = () => {
  const isPremium = localStorage.getItem('isPremium') === 'true';
  const hasOcrAccess = localStorage.getItem('hasOcrAccess') === 'true';
  
  return (
    <div>
      {/* Basic features for all users */}
      <WarrantyList />
      <BasicFileUpload />
      
      {/* Premium features */}
      {isPremium && (
        <>
          <OcrFileUpload />
          <UnlimitedEntries />
          <PremiumDashboard />
        </>
      )}
      
      {/* OCR-specific features */}
      {hasOcrAccess && (
        <OcrProcessing />
      )}
    </div>
  );
};
```

### 3. Entry Limit Checking

```javascript
const checkEntryLimit = async () => {
  try {
    const response = await fetch('/api/user-role/entry-limit', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    });
    
    const limitInfo = await response.json();
    
    if (!limitInfo.canCreate) {
      showUpgradePrompt(limitInfo.remainingEntries);
    }
    
  } catch (error) {
    console.error('Failed to check entry limit:', error);
  }
};
```

## Security Considerations

### 1. Role Validation at Multiple Levels

- **JWT Token**: Contains role information
- **Service Layer**: Validates roles before processing requests
- **Controller Layer**: Checks authentication and authorization
- **Database**: Stores user role information

### 2. Token Refresh and Validation

```javascript
const validateToken = async () => {
  try {
    const response = await fetch('/api/auth/validate', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    });
    
    if (response.status === 401) {
      // Token expired or invalid
      localStorage.clear();
      redirectToLogin();
    }
    
    const validationData = await response.json();
    updateUserFeatures(validationData.user);
    
  } catch (error) {
    console.error('Token validation failed:', error);
  }
};
```

### 3. Automatic Role Checking

The system automatically checks user roles for:
- File uploads with OCR
- Warranty creation (entry limits)
- Premium feature access
- API endpoint access

## Error Handling

### 1. Role-Based Error Messages

```json
{
  "error": "Entry limit reached. Normal users can only have 15 entries. Upgrade to premium for unlimited entries.",
  "type": "ENTRY_LIMIT_EXCEEDED"
}
```

### 2. Feature Access Denied

```json
{
  "ocrEnabled": false,
  "message": "OCR feature requires premium subscription."
}
```

## Testing the Authentication Flow

### 1. Test Normal User Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"normal@example.com","password":"password"}'
```

### 2. Test Premium User Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"premium@example.com","password":"password"}'
```

### 3. Test Role Validation
```bash
curl -X GET http://localhost:8080/api/auth/validate \
  -H "Authorization: Bearer <jwt_token>"
```

## Summary

The new authentication system ensures that:

1. **User roles are properly checked** during login using email and password
2. **JWT tokens contain comprehensive role information**
3. **Features are automatically shown** based on user roles
4. **Security is maintained** at multiple levels
5. **Frontend can easily determine** what features to display
6. **Role upgrades/downgrades** are handled seamlessly
7. **Entry limits are enforced** for normal users
8. **OCR features are restricted** to premium users

This creates a robust, secure, and user-friendly system where users automatically see the features they have access to based on their subscription level.
