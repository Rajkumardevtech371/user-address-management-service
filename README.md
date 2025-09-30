# user-address-management-service

This project is a Spring Boot–based REST API for managing users, their addresses, and audit logs.  
It supports user creation, search, CSV import, and audit log tracking.

---

## Features

- **User Management**
  - Create new users with validation
  - Search and filter users (by username, email, active status)
  - Manage multiple addresses per user
  - Bulk import users from a CSV file

- **Audit Logging**
  - Every user action is logged (create/update/import)
  - View logs with filters (actor, action, date range)

- **CSV Import**
  - Upload CSV file of users
  - Returns an import report with success/failure details

---

## API Endpoints

### Users

####  Search Users

```http
GET http://localhost:8080/api/users
```

**Query Params (optional):**

username → filter by username

email → filter by email

active → filter by active status (true / false)

page → page number (default = 0)

size → page size (default = 20)

sort → field and direction

**Example:**

```
GET http://localhost:8080/api/users?username=raj123&active=true
```

---

#### Create User

```http
POST http://localhost:8080/api/users
Content-Type: application/json
```

**Request Body:**

```json
{
  "username": "raj123",
  "fullName": "Raj Malviya",
  "email": "raj@example.com",
  "active": true,
  "addresses": [
    {
      "line1": "123 Street",
      "city": "Indore",
      "state": "MP",
      "country": "India",
      "postalCode": "452001",
      "primaryAddress": true
    }
  ]
}
```

**Response:**

```json
{
  "id": 1,
  "username": "raj123",
  "fullName": "Raj Malviya",
  "email": "raj@example.com",
  "active": true,
  "addresses": [...]
}
```


### Update User

```
PUT /users/{id}
```

Body (JSON): same as `POST /users`

---

### Delete User

```
DELETE /users/{id}
```







## User Addresses (nested under user)

### Add Address to User

```
POST /users/{userId}/addresses
```

Body (JSON):

```json
{
  "line1": "123 Main Street",
  "city": "Indore",
  "state": "MP",
  "country": "India",
  "postalCode": "452001",
  "primaryAddress": true
}
```

---

### Update Address of User

```
PUT /users/{userId}/addresses/{addressId}
```

---

### Remove Address of User

```
DELETE /users/{userId}/addresses/{addressId}
```

---

## Addresses (direct endpoints)

### List Addresses of User

```
GET /addresses/user/{userId}
```

### Get Address by ID

```
GET /addresses/{addressId}
```

### Create Address for User

```
POST /addresses/user/{userId}
```

### Update Address

```
PUT /addresses/{addressId}
```

### Delete Address

```
DELETE /addresses/{addressId}
```

---

---

#### Import Users via CSV

```http
POST http://localhost:8080/api/users/import
Content-Type: multipart/form-data
```

**Form-data:**

* `file` → attach a CSV file

**Sample CSV (`users.csv`):**

```csv
username,fullName,email,active
raj123,Raj Malviya,raj@example.com,true
neha45,Neha Sharma,neha.sharma@example.com,true
```

**Response (ImportReportDto):**

```json
{
  "total": 5,
  "success": 4,
  "failed": 1,
  "errors": [
    "Row 3: Email already exists"
  ]
}
```

---

### Audit Logs

#### Search Audit Logs

```http
GET http://localhost:8080/api/audit
```

**Query Params (optional):**

action → filter by action type (e.g., USER_CREATE)

from → filter logs created after timestamp (ISO format, e.g. 2025-09-01T00:00:00Z)

to → filter logs created before timestamp (ISO format)

page → page number (default = 0)

size → page size (default = 20)

sort → field and direction
**Example:**

```
GET http://localhost:8080/api/audit?actor=system&action=USER_CREATE
```

**Response:**

```json
{
  "content": [
    {
      "id": 10,
      "createdAt": "2025-09-29T14:12:00Z",
      "actor": "system",
      "action": "USER_CREATE",
      "details": "Created user id=1"
    }
  ],
  "totalElements": 1
}
```

---

## Setup & Run

1. Clone repo
2. Run Spring Boot app:

   ```bash
   ./mvnw spring-boot:run
   ```
3. API available at:

   ```
   http://localhost:8080
   ```

---

## Tech Stack

* **Java 21**
* **Spring Boot 3.4**
* **H2**

---


