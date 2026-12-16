# Shared Office Space Booking Application (MAL2017 Assessment 2)

An Android application implemented in Java for managing bookings across five meeting rooms and two seminar rooms, supporting role-based interfaces for **Managers** and **Employees**.

## Features

- **Role-Based Authentication & Access Control**: Authenticates users against the COMP2000 REST API and routes Managers and Employees to role-specific dashboards using `RoleNavigationFactory`, protected at every Activity by `RoleGuard`.
- **Employee Workflow (E1–E4)**: View only available rooms for a selected date/time slot, submit booking requests (`Pending`), inspect personal reservations, and cancel bookings/requests with confirmation dialogs.
- **Manager Workflow (M1–M4)**: View live status (Vacant/Occupied with occupant name) for all seven spaces, book rooms for themselves or on behalf of other staff, view/cancel personal or company-wide bookings, and approve/reject employee booking and cancellation requests.
- **Staff Account API CRUD (M5 — Manager Only)**: Demonstrates full REST API Create, Read All, Read Specific, Update, and Delete operations on background worker threads.
- **Local SQLite Persistence & Overlap Blocking**: Stores all seven rooms and booking records in SQLite (`BookingDatabaseHelper`) with interval-based overlap detection (`BookingValidator`) and `SharedPreferences` session management (`SessionManager`, storing no raw passwords).
- **Responsive UI**: Supports portrait and landscape orientations (`layout-land`) with adaptive 2-column / 3-column room grids and split booking views.

## Architecture, Design Patterns & SOLID

- **Singleton**: `AppExecutors` (thread pool manager) and `BookingDatabaseHelper` (SQLite connection manager).
- **Repository**: `UserRepository` (REST API) and `BookingRepository` (SQLite business logic).
- **Factory**: `RoleNavigationFactory` (role-based entry routing).
- **Observer / Callback**: `DataCallback<T>` for asynchronous main-thread UI updates.
- **SOLID**: Single Responsibility (`BookingValidator`, `UserJsonParser`, `SessionManager`, `RoleGuard`), Dependency Inversion (`BookingDataSource`, `UserDataSource`), and clear separation of UI, data, and network packages.

## Prerequisites & Setup

1. **Android Studio** (JDK 11+ / Android SDK 24+).
2. **University VPN**: Required to reach the internal coursework API at `http://10.240.72.28/comp2000/coursework/`.
3. Open the project in Android Studio, allow Gradle sync to finish, and run on an emulator or physical Android device.

### API Configuration & Initialization

The API base URL and student identifier (`BSCS2609166`) are configured in `network/ApiConfig.java`, with scoped cleartext permission in `res/xml/network_security_config.xml`.

To initialize the student database and seed test accounts while connected to the University VPN (PowerShell):

```powershell
Invoke-RestMethod -Method Post -Uri "[http://10.240.72.28/comp2000/coursework/create_student/BSCS2609166](http://10.240.72.28/comp2000/coursework/create_student/BSCS2609166)"

Invoke-RestMethod -Method Post -Uri "[http://10.240.72.28/comp2000/coursework/create_user/BSCS2609166](http://10.240.72.28/comp2000/coursework/create_user/BSCS2609166)" -ContentType "application/json" -Body '{"username":"manager_james","password":"password123","firstname":"James","lastname":"Lim","email":"james@company.com","contact":"0123456789","usertype":"manager"}'

Invoke-RestMethod -Method Post -Uri "[http://10.240.72.28/comp2000/coursework/create_user/BSCS2609166](http://10.240.72.28/comp2000/coursework/create_user/BSCS2609166)" -ContentType "application/json" -Body '{"username":"emp_samuel","password":"password123","firstname":"Samuel","lastname":"Raj","email":"samuelraj1234@gmail.com","contact":"0198765432","usertype":"employee"}'
