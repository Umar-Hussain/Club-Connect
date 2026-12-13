# Club Connect

A desktop app for managing university clubs and events. Students discover clubs and register for events, club admins run their club and its events, and a system admin oversees everything. Built in Java (Swing) on a MySQL database using an MVC + DAO structure.

## Features

**Students**
- Register and log in
- Browse and search clubs, send join requests
- Browse and search events, register or cancel a registration
- Automatic waitlist when an event is full, with promotion when a seat frees up
- In-app notifications

**Club admins**
- Apply to become a club admin (request is reviewed by the system admin)
- Approve or reject member join requests
- Create and delete events, with a venue/time conflict check
- See registrations per event and the club's member list

**System admin**
- Approve or reject club admin requests (creates the club and admin account)
- Manage users, students, clubs and events
- Send notifications to a single user or broadcast to everyone

## Tech stack

Java 17+ · Swing · JDBC · MySQL 8 · MVC with DAO layer

## Project structure

```
src/
├── model/        Plain data classes (User, Student, Club, Event, ...)
├── dao/          JDBC data access, one DAO per table group
├── controller/   Business logic per role (Auth, Student, ClubAdmin, SystemAdmin, ...)
└── view/         Swing UI: login panel and one dashboard per role
db/schema.sql     Database schema and default admin account
scripts/run.sh    Compile and run from the command line
```

## Setup

1. **Create the database**

   ```bash
   mysql -u root -p < db/schema.sql
   ```

   This creates `club_connect1` with all tables and a default system admin (`admin` / `admin123`). Change that password after the first login.

2. **Configure the connection** (optional). Defaults are `jdbc:mysql://localhost:3306/club_connect1`, user `root`, empty password. Override with environment variables:

   ```bash
   export CLUB_CONNECT_DB_URL="jdbc:mysql://localhost:3306/club_connect1"
   export CLUB_CONNECT_DB_USER="root"
   export CLUB_CONNECT_DB_PASSWORD="your-password"
   ```

3. **Get MySQL Connector/J** from https://dev.mysql.com/downloads/connector/j/ and put the jar in `lib/` (or set `MYSQL_JAR`).

## Run

From the command line:

```bash
./scripts/run.sh
```

Or open the folder in IntelliJ IDEA, add the Connector/J jar as a library, and run `view.ClubConnectApp`.

## Usage

- Register as a student from the login screen, or apply as a club admin.
- Log in as `admin` to approve club admin requests; each approval creates the club.
- Club admins can then create events; students join clubs and register for events.
