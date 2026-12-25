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
