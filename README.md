# Quantity Measurement Application - REST API

A comprehensive Spring Boot REST API for performing quantity measurement operations with database persistence.

## Project Overview

The Quantity Measurement Application is an enterprise-level REST API built with Spring Boot 3.x and Java 17, designed to handle various quantity measurement operations (ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, CONVERT) with persistent storage in an H2 database.

## Tech Stack

- **Framework**: Spring Boot 4.0.5
- **Java Version**: Java 17
- **Database**: H2 (in-memory)
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven 3.6+
- **API Documentation**: Swagger/OpenAPI 3.0
- **Security**: Spring Security
- **Validation**: Spring Validation (JSR-380)
- **Logging**: SLF4J
- **Build Plugins**: Lombok

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/app/quantitymeasurement/
│   │       ├── QuantityMeasurementApplication.java        # Main Spring Boot class
│   │       ├── controller/
│   │       │   └── QuantityMeasurementController.java     # REST endpoints
│   │       ├── service/
│   │       │   ├── IQuantityMeasurementService.java       # Service interface
│   │       │   └── QuantityMeasurementServiceImpl.java     # Service implementation
│   │       ├── repository/
│   │       │   └── QuantityMeasurementRepository.java     # Spring Data JPA
│   │       ├── model/
│   │       │   ├── QuantityMeasurementEntity.java         # JPA Entity
│   │       │   └── OperationType.java                     # Enum
│   │       ├── dto/
│   │       │   ├── QuantityDTO.java                       # Input DTO
│   │       │   ├── QuantityInputDTO.java                  # Enhanced input DTO
│   │       │   ├── QuantityMeasurementDTO.java            # Output DTO
│   │       │   └── ApiResponse.java                       # Generic response wrapper
│   │       ├── exception/
│   │       │   ├── QuantityMeasurementException.java      # Custom exception
│   │       │   └── GlobalExceptionHandler.java            # Global error handling
│   │       ├── config/
│   │       │   ├── SecurityConfig.java                    # Security configuration
│   │       │   └── OpenApiConfig.java                     # Swagger configuration
│   │       └── unit/
│   │           ├── LengthUnit.java                        # Length units enum
│   │           ├── VolumeUnit.java                        # Volume units enum
│   │           ├── WeightUnit.java                        # Weight units enum
│   │           └── TemperatureUnit.java                   # Temperature units enum
│   └── resources/
│       ├── application.properties                          # Development config
│       ├── application-prod.properties                     # Production config
│       └── data.sql                                        # Initial data (optional)
└── test/
    ├── java/
    │   └── com/app/quantitymeasurement/
    │       ├── QuantityMeasurementControllerTest.java     # Controller tests
    │       └── QuantityMeasurementApplicationTests.java   # Integration tests
    └── resources/
        └── application-test.properties                     # Test config
```

## API Endpoints

### Base URL
```
http://localhost:8080/api/quantity
```

### 1. Perform Operation
**POST** `/operate`

Performs a quantity measurement operation and stores the result in the database.

**Request Body:**
```json
{
  "value": 10.0,
  "unit": "METER",
  "measurementType": "LENGTH",
  "operationType": "ADD"
}
```

**Response:**
```json
{
  "id": 1,
  "thisValue": 10.0,
  "thisUnit": "METER",
  "thisMeasurementType": "LENGTH",
  "thatValue": 0.0,
  "thatUnit": "",
  "thatMeasurementType": "",
  "operation": "ADD",
  "resultValue": 10.0,
  "resultUnit": "METER",
  "resultMeasurementType": "LENGTH",
  "resultString": "10.0 METER",
  "error": false,
  "errorMessage": null,
  "createdAt": "2024-03-30T10:30:00",
  "updatedAt": "2024-03-30T10:30:00"
}
```

**Status**: `201 Created`

### 2. Get All History
**GET** `/history`

Retrieves all operation history from the database.

**Response:**
```json
[
  {
    "id": 1,
    "thisValue": 10.0,
    ...
  },
  {
    "id": 2,
    "thisValue": 20.0,
    ...
  }
]
```

**Status**: `200 OK`

### 3. Get Operations by Type
**GET** `/history/operation/{type}`

Retrieves operations filtered by operation type (ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, CONVERT).

**Example:**
```
GET /history/operation/ADD
```

**Response**: List of operations with type "ADD"

**Status**: `200 OK`

### 4. Get Operations by Measurement Type
**GET** `/history/measurement/{type}`

Retrieves operations filtered by measurement type (LENGTH, VOLUME, WEIGHT, TEMPERATURE).

**Example:**
```
GET /history/measurement/LENGTH
```

**Response**: List of operations for LENGTH measurement type

**Status**: `200 OK`

### 5. Get Error Operations
**GET** `/errors`

Retrieves all operations that resulted in errors.

**Response**: List of error operations

**Status**: `200 OK`

### 6. Health Check
**GET** `/health`

Health check endpoint to verify the API is running.

**Response:**
```
"Quantity Measurement API is running!"
```

**Status**: `200 OK`

## Supported Units

### Length
- MILLIMETER (mm)
- CENTIMETER (cm)
- METER (m)
- KILOMETER (km)
- INCH (in)
- FOOT (ft)
- YARD (yd)
- MILE (mi)

### Volume
- MILLILITER (ml)
- LITER (l)
- GALLON (gal)
- PINT (pt)
- CUP (cup)

### Weight
- MILLIGRAM (mg)
- GRAM (g)
- KILOGRAM (kg)
- POUND (lb)
- OUNCE (oz)
- TON (ton)

### Temperature
- CELSIUS (°C)
- FAHRENHEIT (°F)
- KELVIN (K)

## Operation Types

- **ADD**: Add two quantities
- **SUBTRACT**: Subtract one quantity from another
- **MULTIPLY**: Multiply quantities
- **DIVIDE**: Divide quantities
- **COMPARE**: Compare two quantities
- **CONVERT**: Convert between units

## Building and Running

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build
```bash
mvn clean install
```

### Run Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Run Tests
```bash
mvn test
```

## Configuration

### Development Mode
Uses `application.properties` which enables:
- H2 Console at `http://localhost:8080/h2-console`
- SQL logging
- Debug logging

### Production Mode
Uses `application-prod.properties` which:
- Disables H2 Console
- Uses persistent H2 file database
- Minimal logging
- Database schema validation

To run in production mode:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

## API Documentation

### Swagger UI
Access the interactive API documentation at:
```
http://localhost:8080/swagger-ui.html
```

### OpenAPI JSON
Download the OpenAPI specification at:
```
http://localhost:8080/v3/api-docs
```

## H2 Database Console

The H2 console is available at (development mode only):
```
http://localhost:8080/h2-console
```

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)

## Error Handling

The API uses consistent error responses:

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Input validation failed",
  "details": {
    "value": "Value is required",
    "unit": "Unit is required"
  },
  "httpStatus": 400,
  "timestamp": "2024-03-30T10:30:00",
  "path": "uri=/api/quantity/operate"
}
```

### Error Codes
- `VALIDATION_ERROR`: Input validation failed
- `INVALID_UNIT`: Unit not valid for measurement type
- `INVALID_OPERATION`: Operation type is empty or invalid
- `INVALID_MEASUREMENT_TYPE`: Measurement type is empty or invalid
- `INTERNAL_SERVER_ERROR`: Unexpected server error

## Input Validation

All inputs are validated using JSR-380 (Jakarta Validation):

- **value**: Must be not null and greater than 0
- **unit**: Must be not empty and valid for the measurement type
- **measurementType**: Must be not empty and one of: LENGTH, VOLUME, WEIGHT, TEMPERATURE
- **operationType**: Must be not empty and one of: ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, CONVERT

## Database Schema

### quantity_measurements table

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| this_value | DOUBLE | NOT NULL |
| this_unit | VARCHAR | NOT NULL |
| this_measurement_type | VARCHAR | NOT NULL |
| that_value | DOUBLE | NOT NULL |
| that_unit | VARCHAR | NOT NULL |
| that_measurement_type | VARCHAR | NOT NULL |
| operation | VARCHAR | NOT NULL |
| result_value | DOUBLE | NOT NULL |
| result_unit | VARCHAR | NOT NULL |
| result_measurement_type | VARCHAR | NOT NULL |
| result_string | TEXT | |
| is_error | BOOLEAN | NOT NULL |
| error_message | TEXT | |
| created_at | TIMESTAMP | NOT NULL, IMMUTABLE |
| updated_at | TIMESTAMP | NOT NULL |

## Architecture Patterns

This project follows enterprise-level Spring Boot architecture patterns:

1. **Layered Architecture**
   - Controller Layer: Handles HTTP requests and responses
   - Service Layer: Contains business logic
   - Repository Layer: Handles data persistence
   - Model Layer: Contains JPA entities

2. **Separation of Concerns**
   - Clear responsibility distribution across layers
   - DTOs for data transfer
   - Entities for persistence

3. **Exception Handling**
   - Custom exception classes
   - Global exception handler with @ControllerAdvice
   - Consistent error response format

4. **Validation**
   - Input validation at DTO level
   - Custom validation logic
   - Meaningful error messages

5. **Security**
   - Spring Security configuration
   - CSRF protection
   - HTTP header security

## Logging

### Development Mode
Logs are set to DEBUG level for the application package with detailed SQL logging.

### Production Mode
Logs are set to INFO level with minimal output.

Configure logging in properties files:
```properties
logging.level.com.app.quantitymeasurement=DEBUG
logging.level.org.hibernate.sql=DEBUG
```

## Performance Considerations

1. **Database Indexing**: Ensure indexes are created on frequently queried columns
2. **Caching**: Can be added using Spring Cache for repeated operations
3. **Pagination**: Can be implemented using Spring Data's `PagingAndSortingRepository`
4. **Connection Pooling**: HikariCP is used by default (configured in pom.xml)

## Future Enhancements

- [ ] Implement pagination for large datasets
- [ ] Add caching layer for frequently accessed data
- [ ] Implement user authentication and authorization
- [ ] Add API rate limiting
- [ ] Implement batch operations
- [ ] Add audit logging
- [ ] Create frontend dashboard
- [ ] Add WebSocket support for real-time updates

## Contributing

To contribute to this project:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Support

For support and questions:
- Email: support@quantity-measurement.com
- Website: https://quantity-measurement.com
- Documentation: See swagger-ui.html for API documentation
#   Q u a n t i t y M e a s u r e m e n t B a c k e n d  
 