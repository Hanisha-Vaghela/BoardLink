# BoardLink

Android app (Kotlin + XML) with Firebase Authentication and Firestore.
Week 1: project setup, authentication and role-based dashboards.

## Features
- Splash, developer registration, login, password reset, profile editing, logout
- Session restore on app start
- Admin, Developer and Lab Staff dashboards, with role-based routing
- Admin: user list, search, enable and disable accounts
- Firestore security rules (no self-promotion, no unauthorized reads or writes)

## Roles
| Role | Created by |
|---|---|
| Developer | Public registration in the app |
| Lab Staff | Firebase Console (manually) |
| Admin | Firebase Console (manually) |

## Setup
1. Create a Firebase project and add an Android app with package `com.example.boardlink`.
2. Enable Email/Password sign-in and create a Firestore database.
3. Put your `google-services.json` in the `app/` folder.
4. Publish the rules from `firestore.rules`.
5. Create an Admin and a Lab Staff test account: add the user in Authentication, then add a
   `users/<UID>` document with `name`, `email`, `phone`, `role` (ADMIN or LAB_STAFF) and `status` (ACTIVE).
6. Open in Android Studio and run.

## Test accounts
Created manually in Firebase (fictional). Passwords are shared privately.

**Week 2: Firestore database integration, Board Family management and Hardware Inventory.**

## Features

- Board Family management with Firestore
- Add and view Board Family records
- Edit and update Board Family details
- Archive Board Families
- Hardware inventory management
- Add and view hardware records
- Hardware details with availability and maintenance status
- Duplicate serial number prevention
- Real-time Firestore data updates
- Search hardware by name, model or serial number
- Filter hardware by Board Family, protocol, availability and maintenance status
- Role-based access for Admin, Developer and Lab Staff
- Approval status for hardware submitted by Developers
- Archived record visibility for authorized roles
- Firestore security rules for controlled access
- Loading and error handling for database operations

## Roles

| Role | Permissions |
|---|---|
| Admin | Manage Board Families, hardware records, approvals and archived records |
| Lab Staff | Manage Board Families and hardware records |
| Developer | View approved records and submit hardware for approval |

## Firestore Collections

| Collection | Purpose |
|---|---|
| `users` | Stores user profiles, roles and account status |
| `boardFamilies` | Stores Board Family information |
| `hardware_inventory` | Stores hardware inventory records |
| `boards` | Stores board-related information |
| `requests` | Stores user requests |

## Hardware Information

Hardware records include:

- Hardware name
- Board Family
- Model
- Protocol
- Serial number
- Availability status
- Maintenance status
- Approval status
- Archive status
- Created and updated information

## Setup

1. Complete the Week 1 Firebase setup.
2. Make sure Cloud Firestore is enabled in your Firebase project.
3. Publish the updated Firestore security rules from `firestore.rules`.
4. Confirm that the required collections are available in Firestore.
5. Open the project in Android Studio.
6. Sync Gradle and run the application.
7. Log in using the Admin, Lab Staff or Developer test account.
8. Test Board Family and Hardware Inventory features according to the user's role.

## Testing

- Test adding and editing Board Families.
- Test adding and updating hardware records.
- Verify duplicate serial number validation.
- Test search and filter functionality.
- Verify real-time Firestore updates.
- Test hardware approval and archive functionality.
- Verify role-based permissions using different accounts.
- Test error handling when the network is unavailable.

## Technologies Used

- Kotlin
- XML Layouts
- Android Studio
- Firebase Authentication
- Cloud Firestore
- RecyclerView
- Material UI Components

## Test Accounts

Admin, Lab Staff and Developer accounts are used for role-based testing. Test credentials are maintained privately.
