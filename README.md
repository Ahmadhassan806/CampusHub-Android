# CampusHub — Android Application (Java + XML)

A complete Android application built with **Java**, **XML**, **Material 3**, and **SQLite** covering both **Assignment 2** (Common Screens, Layouts, Validation, Explicit Intents, Night Mode) and **Assignment 3** (Adapters, SQLite Data Integration, Options/Context/Popup Menus, Tab Navigation, and Navigation Drawer).

## Demo Credentials
- **Email:** `student@campus.edu`
- **Password:** `Password123`
*(You can also tap the demo banner on the Login screen to auto-fill, or register a new account.)*

---

## Implemented Features

### Assignment 2: Core Screens & Navigation
1. **Splash Screen (`SplashActivity`)**: Displays app logo and tagline (`ConstraintLayout`), applies saved Day/Night theme, and navigates to `LoginActivity` (or `MainActivity` if already logged in).
2. **Login Screen (`LoginActivity`)**: Email/password validation, authenticates against SQLite `users` table, persists session in `SharedPreferences`, and links to Register & Forgot Password.
3. **Register Screen (`RegisterActivity`)**: Validates Full Name, Email format, Password length ($\ge 6$), and Confirm Password match, then inserts the new user into SQLite.
4. **Forgot Password Screen (`ForgotPasswordActivity`)**: Validates email existence in SQLite and simulates recovery by navigating to `ResetPasswordActivity` with the email extra.
5. **Reset Password Screen (`ResetPasswordActivity`)**: Validates new password & confirmation and updates the user's password in SQLite.
6. **Dashboard Overview (`OverviewFragment` inside `MainActivity`)**: Uses `GridLayout` (`columnCount="2"`) to display 6 module cards (My Tasks, Courses, Add Task, Profile, Toggle Theme, About App) with icons and labels.
7. **Profile Screen (`ProfileActivity`)**: Displays user name, email, role, live SQLite task statistics, a Dark Mode switch, and a **Log Out** button that clears the session and returns to `LoginActivity`.
8. **Resources & Layouts**: Uses `res/values/strings.xml`, `res/values/colors.xml`, `res/values-night/colors.xml`, `LinearLayout`, `GridLayout`, and `ConstraintLayout`.

### Assignment 3: Adapters, SQLite, Menus & Navigation
1. **SQLite Data Source (`DatabaseHelper`)**:
   - Pre-seeded `users`, `tasks`, and `courses` tables with full CRUD operations for tasks and authentication.
2. **Adapters**:
   - `TaskAdapter` (`RecyclerView.Adapter`): Custom adapter rendering tasks with priority badges, completion strike-through, checkbox toggling, 3-dot `PopupMenu`, and long-press `ContextMenu`.
   - `CourseAdapter` (`ArrayAdapter<CourseItem>`): Custom adapter rendering enrolled courses inside a `ListView`.
   - `ArrayAdapter<String>`: Default adapter powering the Priority `Spinner` in `AddEditTaskActivity`.
3. **Menus**:
   - **Options Menu (`options_menu.xml`)**: Toolbar menu for Add Task, Toggle Dark/Light Mode, Profile, About, and Log Out.
   - **Context Menu (`task_context_menu.xml`)**: Long-pressing any task item opens Toggle Complete, Edit Task, and Delete Task.
   - **Popup Menu (`task_popup_menu.xml`)**: Tapping the `⋮` button on a task card opens View Details, Edit Task, Share Summary, and Delete Task.
4. **Tab Navigation (`TabLayout` + `ViewPager2` + `MainPagerAdapter`)**:
   - **Overview** (`OverviewFragment`)
   - **Tasks** (`TasksFragment`)
   - **Courses** (`CoursesFragment`)
5. **Navigation Drawer (`DrawerLayout` + `NavigationView` + `ActionBarDrawerToggle`)**:
   - Slide-out drawer with dynamic user header (`nav_header.xml`) and navigation across Overview, Tasks, Courses, Add Task, Profile, Theme Toggle, and Log Out.

---

## Navigation Flow
```
SplashActivity
 ├── (not logged in) ──▶ LoginActivity
 │                         ├──▶ RegisterActivity ──▶ LoginActivity
 │                         ├──▶ ForgotPasswordActivity ──▶ ResetPasswordActivity ──▶ LoginActivity
 │                         └──▶ MainActivity (Drawer + Tabs)
 └── (logged in) ──────▶ MainActivity
                           ├── Tab 0: OverviewFragment (GridLayout Module Cards)
                           ├── Tab 1: TasksFragment (RecyclerView + SQLite + Context/Popup Menus)
                           ├── Tab 2: CoursesFragment (ListView + ArrayAdapter + SQLite)
                           ├── AddEditTaskActivity (Create/Edit SQLite Task)
                           └── ProfileActivity (User Info, Stats, Theme Toggle, Logout ──▶ LoginActivity)
```

---

## Build & Run
1. Open the project folder in **Android Studio** (or run Gradle from CLI).
2. Sync Gradle and run on an Android Emulator or physical device (API 24+).
