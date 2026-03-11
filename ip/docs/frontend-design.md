# Frontend Design

## Overview

The frontend is a server-rendered JSP application with lightweight JavaScript for form submission, data fetching, and periodic dashboard refresh. It is designed for two user roles:

- `ADMIN`: views campus-wide operational dashboards
- `STAFF`: views the dashboard and submits new waste entries

## Technology Stack

- JSP for page rendering
- HTML5 for structure
- CSS for layout and presentation
- Vanilla JavaScript with `fetch()` for API calls

## Frontend Architecture

```mermaid
flowchart LR
    U[User Browser] --> P[JSP Pages]
    P --> C[styles.css]
    P --> J1[login.js]
    P --> J2[dashboard.js]
    J1 --> A1[/POST /api/login/]
    J2 --> A2[/GET /api/dashboard-summary/]
    J2 --> A3[/GET /api/bin-status/]
    J2 --> A4[/GET /api/waste-records/]
    J2 --> A5[/GET /api/alerts/]
    J2 --> A6[/POST /api/waste-entry/]
    J2 --> A7[/POST /api/logout/]
```

## Page Design

### `index.jsp`

- Entry redirect page
- If session exists, forwards user to the correct dashboard by role
- Otherwise redirects to `login.jsp`

### `login.jsp`

- Single login card layout
- Collects `username` and `password`
- Uses `login.js` to submit credentials asynchronously
- Displays server validation or login failure messages inline

### `staff-dashboard.jsp`

- Role-specific operational page for campus staff
- Contains:
- Waste entry form
- Summary cards
- Category totals
- Bin status table
- Recent waste logs table
- Active alerts list

The page embeds:

- `data-context-path` for API base path resolution
- `data-role` for runtime context

### `admin-dashboard.jsp`

- Similar dashboard layout to staff view
- Does not include the waste entry form
- Focused on monitoring and oversight

## JavaScript Design

### `login.js`

Responsibility:

- Capture login form submit
- Send `application/x-www-form-urlencoded` payload to `/api/login`
- Redirect by returned role

Flow:

```mermaid
sequenceDiagram
    participant User
    participant LoginPage
    participant LoginJS
    participant API as /api/login

    User->>LoginPage: Enter username/password
    User->>LoginJS: Submit form
    LoginJS->>API: POST credentials
    API-->>LoginJS: success + role / error
    LoginJS-->>User: Show error or redirect
```

### `dashboard.js`

Responsibility:

- Load dashboard summary
- Load bin table and bin dropdown
- Load recent records
- Load alerts
- Submit waste entry for staff users
- Trigger logout
- Auto-refresh dashboard data every 15 seconds

Main client-side functions:

- `apiGet(path)`: central GET wrapper with unauthorized redirect
- `loadSummary()`: updates stat cards and category totals
- `loadBins()`: renders bin table and staff form dropdown
- `loadRecords()`: renders latest waste logs
- `loadAlerts()`: renders unresolved alert list
- `refreshAll()`: loads all dashboard widgets concurrently

## UI Components

### Authentication View

- Centered login card
- Minimal fields for quick operator access
- Inline message block for feedback

### Dashboard Cards

- `Total Entries Today`
- `Bins Over Limit`
- `Unresolved Alerts`

### Data Tables

- Bin capacity table
- Recent waste log table

### Alerts Panel

- Unordered list of active alerts
- Each item shows type, severity, message, and timestamp

### Waste Entry Form

Visible only on staff dashboard:

- Bin selector
- Category selector
- Weight input
- Fill percentage input
- Optional notes field

## Frontend Data Flow

```mermaid
flowchart TD
    A[Page Load] --> B[dashboard.js initializes]
    B --> C[Fetch summary]
    B --> D[Fetch bin status]
    B --> E[Fetch waste records]
    B --> F[Fetch alerts]
    D --> G[Render bin table]
    D --> H[Populate staff bin dropdown]
    C --> I[Render summary cards]
    E --> J[Render records table]
    F --> K[Render alerts list]
    L[Staff submits form] --> M[POST waste entry]
    M --> N[Refresh all widgets]
```

## Frontend Validation

Client-side validation in `dashboard.js`:

- Category must be one of the defined enums
- Weight must be greater than `0`
- Fill percentage must be between `0` and `100`

Client-side validation in `login.js` relies mainly on HTML required fields. Final validation is performed by the backend.

## Role-Based UX

- Unauthenticated users are redirected to `login.jsp`
- Non-admin users attempting to access admin dashboard are redirected to `staff-dashboard.jsp`
- Staff users can create entries
- Admin users are limited to monitoring views

## Design Strengths

- Small frontend surface area
- Clear separation between page rendering and API calls
- Simple role-based navigation
- Dashboard refresh is automatic and easy to understand

## Current Limitations

- No component framework, so logic is centralized in plain JS files
- Polling is fixed at 15 seconds rather than event-driven
- Error states are basic and mostly text-only
- No pagination, filtering, or search in tables
- Staff and admin dashboards duplicate most markup

## Suggested Future Improvements

- Extract common dashboard JSP sections into reusable includes
- Add loading and empty states for each widget
- Add filters for bin category, location, and alert severity
- Replace polling with WebSocket or SSE for near real-time updates
- Improve form feedback with field-level validation
