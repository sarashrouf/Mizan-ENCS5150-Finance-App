 # Mizan - Personal Finance Management App

Mizan is an Android mobile application developed using Android Studio that helps users manage their personal finances by tracking income, expenses, budgets, and financial reports.

The application stores data locally using SQLite database and provides a clean user interface with light and dark mode support.
---
## ✨ Features

### 🔐 User Authentication
- Sign Up / Sign In with email & password validation
- "Remember Me" functionality using SharedPreferences
- Secure session management

### 🏠 Dashboard (Home)
- Account overview with balance & monthly change
- Income vs Expenses pie chart (MPAndroidChart)
- Monthly expenses bar chart
- Recent transactions list
- Budget progress indicators with color-coded alerts

### 💰 Income & Expense Tracking
- Add, edit, and delete transactions
- Categorize transactions (custom categories supported)
- Date picker for transaction dates
- Description field for notes
- Real-time transaction list updates

### 📊 Budgets & Goals
- Set monthly budgets per category
- Track spending progress with visual progress bars
- Configurable alerts (e.g., notify at 75% spent)
- Budget alerts when spending reaches the threshold

### 📈 Financial Reports
- Generate Daily, Weekly, Monthly, or Yearly reports
- Visual charts using MPAndroidChart
- Pie Chart (Income vs Expenses)
- Bar Chart (Monthly expense trends)
- Summary metrics: Total Income, Expenses, Balance

### 👤 Profile Management
- View and edit personal information
- Change password with validation
- Upload profile photo (URI persistence)

### ⚙️ Settings
- 🌙 Dark / Light theme toggle
- Default period selection for dashboard
- Manage income/expense categories (CRUD)

### 🔒 Privacy & Security
- 100% Local Storage using SQLite
- No internet connection required after installation
- User data isolation by email
  ---
  ## 🛠 Technologies Used

- Java
- Android SDK
- SQLite
- Material Design 3
- MPAndroidChart
- Navigation Component
- RecyclerView
- SharedPreferences
- NotificationManager

  ---

## Screenshots

### Login
![Login](screenshots/login.png)

### Sign Up
![Sign Up](screenshots/signup.png)

### Home Dashboard
![Home](screenshots/home_light.png)

### Reports
![Reports](screenshots/reports.png)

### Profile
![Profile](screenshots/profile.png)

### Budgets and Goals
![Budgets](screenshots/budgets.png)

---

## Project Structure
app/
├── src/main/
│   ├── java/birzeit/edu/a1220481_1220686_courseproject/
│   │   ├── adapters/
│   │   ├── database/
│   │   ├── models/
│   │   ├── ui/
│   │   ├── utils/
│   │   ├── activities/
│   │   └── MainActivity.java
│   │
│   ├── res/
│   │   ├── layout/
│   │   ├── menu/
│   │   ├── drawable/
│   │   └── values/
│   │
│   └── AndroidManifest.xml
│
├── build.gradle

---


## How to Run

1. Clone the repository
```bash
git clone https://github.com/sarashrouf/Mizan-ENCS5150-Finance-App.git


2. Open the project in Android Studio

3. Sync Gradle

4. Run the application on an emulator or Android device.

---
## Course

ENCS5150 – Advanced Computer Systems Engineering Laboratory  
Birzeit University 
