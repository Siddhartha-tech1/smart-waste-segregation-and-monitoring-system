# Smart Waste Monitoring

Smart Waste Monitoring is a Java Servlet and JSP web application for tracking waste bin status, waste entries, alerts, and dashboard summaries for a college campus.

## Tech Stack

- Frontend: JSP, HTML, CSS, JavaScript
- Backend: Java Servlet API
- Database: MySQL 8
- Build Tool: Maven
- Deployment: Apache Tomcat 9

## Project Structure

```text
smart-waste-monitoring/
|- pom.xml
|- README.md
|- database/
|  |- 01_schema.sql
|  |- 02_test_data.sql
|- src/
   |- main/
      |- java/com/campus/waste/
      |  |- config/
      |  |- filter/
      |  |- model/
      |  |- servlet/
      |  |- util/
      |- webapp/
         |- css/
         |- js/
         |- WEB-INF/
         |- index.jsp
         |- login.jsp
         |- staff-dashboard.jsp
         |- admin-dashboard.jsp
```

## Features

- User login for `ADMIN` and `STAFF`
- Waste entry submission
- Live bin status view
- Recent waste records
- Active alerts
- Dashboard summary with category totals
- Session-based authentication
- Role-based page protection

## Prerequisites

Install these before running the project:

- JDK 11 or higher
- Maven 3.8 or higher
- MySQL 8
- Apache Tomcat 9

Recommended local setup used for this project:

- Java: `JDK 21`
- Maven: `3.9.13`
- MySQL port: `3306`
- Tomcat: `9.x`

## Install Required Software

Official download pages:

- JDK: `https://adoptium.net/releases.html`
- Maven: `https://maven.apache.org/download.cgi`
- MySQL: `https://dev.mysql.com/downloads/installer/`
- Tomcat 9: `https://tomcat.apache.org/download-90.cgi`

## Configure Java and Maven on Windows

### Set `JAVA_HOME`

Set `JAVA_HOME` to your JDK root folder, for example:

```text
C:\Program Files\Java\jdk-21.0.10
```

### Set `MAVEN_HOME`

Set `MAVEN_HOME` to your extracted Maven folder, for example:

```text
C:\Users\SIDDHARTHA\Downloads\apache-maven-3.9.13-bin\apache-maven-3.9.13
```

### Add to `Path`

Add these entries to Windows `Path`:

```text
%JAVA_HOME%\bin
%MAVEN_HOME%\bin
```

### Verify Installation

Open a new PowerShell or Command Prompt and run:

```powershell
java -version
mvn -version
```

## Database Setup

### Step 1: Start MySQL

Make sure your MySQL server is running.

### Step 2: Create Database and Tables

Run these SQL files:

- [database/01_schema.sql](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/database/01_schema.sql)
- [database/02_test_data.sql](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/database/02_test_data.sql)

If using MySQL Shell:

1. Connect to MySQL:

```sql
\connect root@localhost:3306
```

2. Switch to SQL mode:

```sql
\sql
```

3. Run the SQL files:

```sql
source "C:/Users/SIDDHARTHA/OneDrive/Desktop/codex ip/database/01_schema.sql"
source "C:/Users/SIDDHARTHA/OneDrive/Desktop/codex ip/database/02_test_data.sql"
```

4. Verify the sample users:

```sql
USE smart_waste_db;
SELECT username, password_hash, role FROM Users;
```

Expected rows:

- `admin1 / admin123 / ADMIN`
- `staff1 / staff123 / STAFF`
- `staff2 / staff123 / STAFF`

## Database Connection Configuration

The backend connection file is:

- [DBConnection.java](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/src/main/java/com/campus/waste/config/DBConnection.java)

Default JDBC URL:

```text
jdbc:mysql://localhost:3306/smart_waste_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

This project currently uses local MySQL credentials in `DBConnection.java`.

For safer deployment, prefer environment variables:

- `SWM_DB_URL`
- `SWM_DB_USER`
- `SWM_DB_PASS`

Example PowerShell values:

```powershell
$env:SWM_DB_URL="jdbc:mysql://localhost:3306/smart_waste_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:SWM_DB_USER="root"
$env:SWM_DB_PASS="your_mysql_password"
```

## Build the Backend

From the project root folder:

```powershell
cd "C:\Users\SIDDHARTHA\OneDrive\Desktop\codex ip"
mvn clean package
```

If build succeeds, the generated WAR file will be:

- [target/smart-waste-monitoring.war](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/target/smart-waste-monitoring.war)

## Deploy to Tomcat

### Step 1: Locate Tomcat

Extract or install Tomcat 9, for example:

```text
C:\apache-tomcat-9.x.x
```

### Step 2: Copy WAR File

Copy:

- [target/smart-waste-monitoring.war](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/target/smart-waste-monitoring.war)

Into:

```text
C:\apache-tomcat-9.x.x\webapps\
```

### Step 3: Start Tomcat

Run:

```powershell
C:\apache-tomcat-9.x.x\bin\startup.bat
```

### Step 4: Open the Application

Open in browser:

```text
http://localhost:8080/smart-waste-monitoring/
```

You can also directly open:

```text
http://localhost:8080/smart-waste-monitoring/login.jsp
```

## Login Credentials

Sample users from test data:

- `admin1 / admin123`
- `staff1 / staff123`

## Frontend Pages

Available JSP pages:

- `index.jsp`
- `login.jsp`
- `staff-dashboard.jsp`
- `admin-dashboard.jsp`

Frontend assets:

- [styles.css](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/src/main/webapp/css/styles.css)
- [login.js](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/src/main/webapp/js/login.js)
- [dashboard.js](C:/Users/SIDDHARTHA/OneDrive/Desktop/codex%20ip/src/main/webapp/js/dashboard.js)

## Backend API Endpoints

- `POST /api/login`
- `POST /api/logout`
- `POST /api/waste-entry`
- `GET /api/waste-records`
- `GET /api/bin-status`
- `GET /api/alerts`
- `GET /api/dashboard-summary`

## Daily Local Run Process

When you want to open the project again later:

1. Start MySQL.
2. Start Tomcat.
3. Open:

```text
http://localhost:8080/smart-waste-monitoring/
```

If you changed code:

1. Run:

```powershell
cd "C:\Users\SIDDHARTHA\OneDrive\Desktop\codex ip"
mvn clean package
```

2. Replace the WAR in Tomcat `webapps`.
3. Delete old exploded folder if it exists:

```text
webapps\smart-waste-monitoring
```

4. Restart Tomcat.

## Troubleshooting

### `mvn` not recognized

Java or Maven is not correctly added to `Path`.

Run:

```powershell
java -version
mvn -version
```

### Login shows `Login failed.`

Possible causes:

- MySQL server is not running
- `smart_waste_db` was not created
- `01_schema.sql` or `02_test_data.sql` was not executed
- MySQL username or password in `DBConnection.java` is wrong

Check in MySQL:

```sql
USE smart_waste_db;
SELECT username, password_hash, role FROM Users;
```

### Application not opening

Check:

- Tomcat is running
- The WAR is copied to `webapps`
- URL is correct:

```text
http://localhost:8080/smart-waste-monitoring/
```

### Changes not visible after rebuild

You probably deployed an old WAR.

Do this:

1. Stop Tomcat
2. Replace the WAR in `webapps`
3. Delete old `webapps\smart-waste-monitoring`
4. Start Tomcat again

## GitHub Safety Note

If you want to upload this project to GitHub, do not keep real database passwords in source code.

Before pushing publicly:

- remove hardcoded secrets from `DBConnection.java`
- use environment variables instead
- rotate any password that was already stored in the repo

## License

This project is for educational and local deployment use unless you add your own production deployment, security hardening, and secret management.
