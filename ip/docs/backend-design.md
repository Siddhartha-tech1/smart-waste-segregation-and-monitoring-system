# Backend Design

## Overview

The backend is a Java Servlet application deployed as a WAR on Tomcat. It exposes session-based HTTP endpoints for authentication, dashboard data retrieval, waste logging, and alert generation. MySQL is the persistent store.

## Technology Stack

- Java Servlet API
- JDBC
- MySQL 8
- Maven
- Apache Tomcat 9
- Gson for JSON serialization

## Backend Architecture

```mermaid
flowchart LR
    C[Client Browser] --> F[AuthFilter]
    F --> S[Servlet Layer]
    S --> U[Utility Layer]
    S --> D[DBConnection]
    U --> D
    D --> M[(MySQL Database)]
```

## Package Design

### `config`

- `DBConnection`
- Centralizes JDBC driver loading
- Reads DB settings from environment variables with hardcoded fallbacks

### `filter`

- `AuthFilter`
- Enforces authentication on protected pages and API routes
- Redirects browser requests to login page
- Returns JSON `401` for unauthorized API requests

### `model`

- `WasteCategory`
- Enum for allowed waste categories

### `servlet`

- `LoginServlet`
- `LogoutServlet`
- `WasteEntryServlet`
- `WasteRecordsServlet`
- `BinStatusServlet`
- `AlertsServlet`
- `DashboardSummaryServlet`

### `util`

- `AuthUtil`
- `JsonUtil`
- `ValidationUtil`
- `AlertService`

## Request Lifecycle

```mermaid
sequenceDiagram
    participant Browser
    participant Filter as AuthFilter
    participant Servlet
    participant DB as MySQL

    Browser->>Filter: HTTP request
    Filter->>Filter: Check public/protected path
    alt unauthorized API
        Filter-->>Browser: 401 JSON
    else unauthorized page
        Filter-->>Browser: Redirect to login.jsp
    else authorized
        Filter->>Servlet: Forward request
        Servlet->>DB: Execute SQL via JDBC
        DB-->>Servlet: Result
        Servlet-->>Browser: JSON or redirect
    end
```

## Core Backend Components

### Authentication and Session Management

`LoginServlet`:

- Accepts username and password
- Validates non-empty input
- Checks `Users` table for matching credentials
- Creates `HttpSession`
- Stores:
- `userId`
- `role`
- `fullName`
- `username`

`LogoutServlet`:

- Invalidates the current session if present
- Returns success JSON

`AuthFilter`:

- Allows public access to:
- `/`
- `/index.jsp`
- `/login.jsp`
- `/api/login`
- static CSS and JS
- Requires session for all other routes
- Prevents non-admin access to `admin-dashboard.jsp`

## API Design

### `POST /api/login`

Purpose:

- Authenticates user and creates session

Success response:

- `success`
- `message`
- `role`

### `POST /api/logout`

Purpose:

- Terminates user session

### `GET /api/dashboard-summary`

Purpose:

- Returns top-level metrics for dashboards

Response includes:

- total entries recorded today
- bins over safe capacity limit
- unresolved alerts
- category-wise waste totals for current day

### `GET /api/bin-status`

Purpose:

- Returns current status of all bins

Fields include:

- `binId`
- `binCode`
- `location`
- `category`
- `currentFillPercent`
- `capacityLimitPercent`
- `status`

### `GET /api/waste-records`

Purpose:

- Returns recent waste log records

Features:

- supports `limit`
- hard cap of `100`

### `GET /api/alerts`

Purpose:

- Returns recent alerts

Features:

- supports `limit`
- supports `unresolvedOnly=true`

### `POST /api/waste-entry`

Purpose:

- Stores a new waste entry from staff
- Updates bin fill state
- Creates alerts where needed

## Waste Entry Transaction Design

`WasteEntryServlet` uses an explicit transaction to keep multiple write operations consistent.

```mermaid
flowchart TD
    A[Receive waste entry] --> B[Validate session and inputs]
    B --> C[Begin DB transaction]
    C --> D[Lock selected bin row FOR UPDATE]
    D --> E[Validate bin exists and category matches]
    E --> F[Update WasteBins fill percent and status]
    F --> G[Insert WasteRecords row]
    G --> H[Create bin-capacity alert if needed]
    H --> I[Create daily-threshold alert if needed]
    I --> J[Commit transaction]
    J --> K[Return success JSON]
```

Why the transaction matters:

- Prevents partial updates between bin status and waste records
- Ensures alert creation uses the same committed write context
- Uses row locking on the selected bin to reduce conflicting updates

## Alert Generation Design

`AlertService` contains business rules for alert creation.

### Bin Capacity Alert

Triggered when:

- `fillPercent >= capacity_limit_percent`

Behavior:

- Checks for an existing unresolved alert for that bin
- Creates a new `BIN_CAPACITY` alert only if one does not already exist
- Severity rules:
- `CRITICAL` for `>= 95%`
- `HIGH` for `>= 85%`
- `MEDIUM` otherwise above limit

### Daily Threshold Alert

Triggered when:

- Total waste weight for a category on the current day exceeds configured threshold

Thresholds:

- `BIO_DEGRADABLE`: `150 kg`
- `PLASTIC`: `100 kg`
- `PAPER`: `120 kg`
- `METAL`: `120 kg`

Behavior:

- Calculates daily category total from `WasteRecords`
- Avoids duplicate unresolved daily alerts for the same category and day

## Data Model Design

```mermaid
erDiagram
    Users ||--o{ WasteRecords : records
    WasteBins ||--o{ WasteRecords : receives
    WasteBins ||--o{ Alerts : triggers
    Users ||--o{ Alerts : resolves

    Users {
        int user_id PK
        varchar username
        varchar password_hash
        varchar full_name
        varchar email
        enum role
        timestamp created_at
    }

    WasteBins {
        int bin_id PK
        varchar bin_code
        varchar location
        enum category
        decimal capacity_kg
        decimal current_fill_percent
        decimal capacity_limit_percent
        enum status
        timestamp last_updated
    }

    WasteRecords {
        bigint record_id PK
        int bin_id FK
        int staff_id FK
        enum category
        decimal weight_kg
        decimal fill_percent_after_entry
        varchar notes
        timestamp recorded_at
    }

    Alerts {
        bigint alert_id PK
        int bin_id FK
        enum alert_type
        varchar message
        enum severity
        tinyint is_resolved
        timestamp created_at
        timestamp resolved_at
        int resolved_by FK
    }
```

## SQL Responsibilities by Endpoint

- `LoginServlet`: reads `Users`
- `DashboardSummaryServlet`: aggregates `WasteRecords`, `WasteBins`, `Alerts`
- `BinStatusServlet`: reads `WasteBins`
- `WasteRecordsServlet`: joins `WasteRecords`, `WasteBins`, `Users`
- `AlertsServlet`: reads `Alerts` with optional `WasteBins` join
- `WasteEntryServlet`: updates `WasteBins`, inserts `WasteRecords`, inserts `Alerts`

## Security Model

Current controls:

- Session-based authentication
- Filter-based route protection
- Role gate for admin dashboard
- Prepared statements for SQL queries
- Server-side input validation for critical values

Current weaknesses:

- Passwords are checked as plain text against `password_hash`
- No password hashing or salting is implemented in practice
- No CSRF protection
- No rate limiting on login
- DB fallback credentials remain in source code

## Error Handling Strategy

- Most API endpoints return JSON with:
- `success`
- `message`

Patterns:

- `400` for invalid input
- `401` for unauthorized access
- `404` when a requested bin does not exist
- `500` for database or unexpected failures

## Deployment Design

Build and runtime model:

- Maven packages the app as `smart-waste-monitoring.war`
- WAR is deployed to Tomcat
- Tomcat serves JSP pages and API servlets
- MySQL runs separately and is accessed through JDBC

## Suggested Future Improvements

- Introduce DAO or service layers to reduce SQL in servlets
- Replace plain-text password checks with hashed passwords
- Add CSRF protection for session-authenticated POST routes
- Move duplicated query/result mapping into reusable helpers
- Add centralized exception logging
- Split admin and staff API permissions more strictly
- Add automated tests for transaction and alert rules
