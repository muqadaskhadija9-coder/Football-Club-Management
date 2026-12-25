# Football Club Management System

A Java Swing desktop application for managing a football club: players, coaches, training sessions, fixtures, performance records and monthly wages. Data is saved in an MS Access database and the program is protected by a login.

Course: Object-Oriented Programming (Java), CSL-210

## Team
- Ali Hamza - 02-134261-090
- Faiq Majeed - 02-134261-059
- Khadija Muqadas - 02-134261-015

## Features
- Login and register (passwords are saved as SHA-256 hashes)
- Dashboard with key numbers and a pitch view of the squad
- Players: add, update, delete, search
- Coaches: add, delete, search
- Training sessions: book, reschedule, cancel, delete (checks clashes and coach availability)
- Fixtures: add, update result, delete
- Performance records and training plans
- Payroll: wage by contract type (Fixed, Appearance, Performance) and payslip files
- CSV export and an activity log

## OOP concepts used
Encapsulation, inheritance (`Person` -> `Player`, `Coach`; `BasePanel` -> pages), abstraction, polymorphism (`refresh()`), interface (`Refreshable`), association, aggregation, composition, exception handling and file handling.

## Requirements
- JDK 17 or later
- UCanAccess JAR (`ucanaccess-5.4.0-uber.jar`), added to the project Libraries

## How to run (NetBeans)
1. Open the project in NetBeans.
2. The UCanAccess JAR is already in `lib`. If NetBeans reports it missing, right-click **Libraries > Add JAR/Folder** and select it.
3. Keep all Java files in the `footballclub` package.
4. Put `coaches.txt` in the project folder (next to `src`).
5. Press F6 (Run Project). The program starts at `LoginFrame.java`.

## Login
Username: `admin`  Password: `admin123` (demo account). You can also register a new account.

## Database
The file `club.accdb` is created in the project folder on the first run. No password is needed. Close it in MS Access while the program is running.
