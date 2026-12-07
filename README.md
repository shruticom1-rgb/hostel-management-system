# Hostel Management System - Login & Sign Up

A Java-based hostel management system with login and sign up functionality.

## Project Structure

```
ADBMS Project/
├── src/
│   ├── DatabaseConnection.java    # Database connection configuration
│   ├── User.java                  # User model class
│   ├── UserDAO.java               # User database operations
│   ├── LoginFrame.java            # Login GUI
│   ├── SignupFrame.java           # Sign up GUI
│   └── MainApplication.java       # Main application entry point
├── lib/
│   └── (Add MySQL JDBC driver here)
└── hostel_management_schema.sql   # Database schema
```

## Prerequisites

1. **Java Development Kit (JDK)** - Version 17 or higher
2. **MySQL Server** - Running and reachable by the application

## Setup Instructions

### 1. Create Database

1. Open MySQL Command Line or MySQL Workbench
2. Run the SQL script from `hostel_management_schema.sql`:
   ```sql
   -- Copy and paste the contents of hostel_management_schema.sql
   ```

### 2. Configure Database Credentials

The Spring Boot application reads these environment variables and does not use an in-memory or dummy fallback:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/hostel_management"
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

### 3. Compile and Run

```powershell
.\.tools\maven\maven-3.9.15\bin\mvn.cmd spring-boot:run
```

Open `http://localhost:8080` after the application starts.

**Alternative: Package and Run**
```bash
.\.tools\maven\maven-3.9.15\bin\mvn.cmd package
java -jar target/hostel-management-1.0.0.jar
```

The dashboard statistics are queried from `users`, `rooms`, `allocations`, and `fees` each time the dashboard is opened. Rooms and bookings use the same database tables.

## Features

### Login Page
- Username/password authentication
- Redirect to sign up page
- Input validation
- Error messages for invalid credentials

### Sign Up Page
- Register new users with:
  - Full Name
  - Email
  - Phone Number
  - Username
  - Password (with confirmation)
  - Role selection (Student, Manager, Staff)
- Input validation:
  - Email format validation
  - Phone number validation (10 digits)
  - Password length check (minimum 6 characters)
  - Duplicate username/email check
- Success/error messages

## Sample Credentials (After Setup)

**Admin Login:**
- Username: `admin`
- Password: `admin`

**Student Login:**
- Username: `john123`
- Password: `john`

## Database Schema

### Users Table
- `user_id` - Primary key (auto-increment)
- `name` - Full name
- `email` - Email address (unique)
- `phone` - Phone number
- `username` - Username (unique)
- `password` - Hashed password
- `role` - User role (Student, Manager, Staff)
- `registration_date` - Registration timestamp
- `status` - Account status (Active/Inactive)

### Additional Tables (For Future Use)
- **rooms** - Room management
- **allocations** - Room allocations to students
- **complaints** - Hostel complaints/issues
- **fees** - Fee management

## Password Security Note

⚠️ **Important**: The current implementation uses a simple hash function. For production, use proper password hashing like **bcrypt** or **Argon2**.

To implement bcrypt, add the dependency:
```xml
<!-- In pom.xml if using Maven -->
<dependency>
    <groupId>org.mindrot</groupId>
    <artifactId>jbcrypt</artifactId>
    <version>0.4</version>
</dependency>
```

## Future Enhancements

- [ ] Implement bcrypt password hashing
- [ ] Add email verification
- [ ] Implement password reset functionality
- [ ] Add user profile management
- [ ] Create admin dashboard
- [ ] Add room allocation interface
- [ ] Implement complaint tracking system
- [ ] Add fee management module
- [ ] Database backup/restore functionality

## Troubleshooting

### "No suitable driver found"
- Ensure MySQL JDBC driver is in the `lib/` folder
- Add `lib/*` to classpath when compiling/running

### "Connection refused"
- Verify MySQL server is running
- Check database credentials in `DatabaseConnection.java`
- Ensure database name is correct

### "Access denied for user"
- Update username and password in `DatabaseConnection.java`
- Verify MySQL user has proper permissions

### "Table doesn't exist"
- Run the SQL schema file to create tables
- Ensure you're using the correct database name

## License

This project is for educational purposes.
