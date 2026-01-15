# 📖 Daily Quote App

A beautiful, feature-rich Android quote discovery app built with **Jetpack Compose** and **Supabase**. Get inspired daily with curated quotes, save your favorites, and share wisdom with friends!

---

## ✨ What This App Does

**Daily Quote** helps you discover, collect, and share inspirational quotes. Here's what you can do:

1. **Get a fresh quote every day** - Open the app to see a new inspiring quote
2. **Browse by category** - Find quotes about Motivation, Love, Success, Wisdom, and more
3. **Save your favorites** - Build your personal quote collection
4. **Share beautiful quote cards** - Create stunning images to share on social media
5. **Customize your experience** - Choose themes, colors, and font sizes
6. **Stay inspired** - Get daily notifications and home screen widgets

---

## 🎯 Features Overview

### 1. Authentication & User Accounts
| Feature | Description |
|---------|-------------|
| 📧 **Sign Up** | Create an account with email and password |
| 🔑 **Login/Logout** | Securely access your account |
| 🔄 **Change Password** | Update your password using current and new password in Profile |
| 👤 **User Profile** | Manage your name and avatar |
| 💾 **Stay Logged In** | Your session persists across app restarts |

**How it works:** The app uses Supabase Auth for secure authentication. Your data syncs across devices when logged in.

---

### 2. Quote Browsing & Discovery
| Feature | Description |
|---------|-------------|
| 🏠 **Home Feed** | Scrollable list of quotes with smooth infinite scrolling |
| 📂 **Browse by Category** | 5+ categories: Motivation, Love, Success, Wisdom, Humor |
| 🔍 **Search Quotes** | Find quotes by keyword |
| ✍️ **Filter by Author** | Discover quotes from your favorite authors |
| 🔄 **Pull-to-Refresh** | Swipe down to load new quotes |
| ⏳ **Loading States** | Smooth loading animations and empty state handling |

**How it works:** Quotes are stored in Supabase Database with 100+ quotes across categories. The app fetches and displays them with smooth animations.

---

### 3. Favorites & Collections
| Feature | Description |
|---------|-------------|
| ❤️ **Save to Favorites** | Tap the heart icon to save any quote |
| 📚 **Favorites Screen** | View all your saved quotes in one place |
| 📁 **Custom Collections** | Create collections like "Morning Motivation" or "Work Quotes" |
| ➕➖ **Manage Quotes** | Add or remove quotes from any collection |
| ☁️ **Cloud Sync** | Favorites sync across all your devices |

**How it works:** Your favorites are stored both locally (for offline access) and in the cloud via Supabase. Changes sync automatically when you're online.

---

### 4. Daily Quote & Notifications
| Feature | Description |
|---------|-------------|
| 🌟 **Quote of the Day** | Featured quote displayed prominently on home screen |
| 🔄 **Daily Updates** | New quote every day (server-side rotation) |
| 🔔 **Push Notifications** | Get reminded to read your daily quote |
| ⏰ **Custom Schedule** | Set your preferred notification time in settings |

**How it works:** The app uses Android's notification system to send daily reminders. You can enable/disable and set the time in Settings.

---

### 5. Sharing & Export
| Feature | Description |
|---------|-------------|
| 📤 **Share as Text** | Quick share via any messaging app |
| 🎨 **Quote Cards** | Generate beautiful quote images with styled backgrounds |
| 💾 **Save to Device** | Download quote cards as images |
| 🖼️ **3 Card Styles** | Choose from Minimal, Bold, or Elegant templates |

**How it works:** 
1. Open any quote
2. Tap the "Share" button
3. Choose a card style (Minimal, Bold, or Elegant)
4. Share directly or save the image

The app uses Android Canvas to render beautiful quote cards that you can share anywhere.

---

### 6. Personalization & Settings
| Feature | Description |
|---------|-------------|
| 🌓 **Dark/Light Mode** | Toggle between themes |
| 🎨 **Accent Colors** | Choose from Blue, Purple, or Teal |
| 🔤 **Font Size** | Adjust text size (0.8x to 1.4x) for better readability |
| 💾 **Persistent Settings** | Your preferences are saved and sync to your profile |

**How it works:** Settings are stored using Android DataStore and apply immediately. Theme changes affect the entire app in real-time.

---

### 7. Home Screen Widget
| Feature | Description |
|---------|-------------|
| 📱 **Widget Display** | View Quote of the Day directly on your home screen |
| 🔄 **Daily Updates** | Widget refreshes automatically each day |
| 👆 **Tap to Open** | Tap the widget to open the app at that quote |

**How it works:** 
1. Long-press on your home screen
2. Select "Widgets"
3. Find "Daily Quote" and drag it to your home screen

The widget uses Jetpack Glance and updates whenever new quotes are fetched.

---

## 🏗️ Architecture & Tech Stack

```
┌─────────────────────────────────────────────────┐
│                    UI Layer                      │
│         Jetpack Compose + Material 3             │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│               ViewModel Layer                    │
│         MVVM Pattern + StateFlow                 │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│              Repository Layer                    │
│         Data Abstraction + Caching               │
└────────────────────┬────────────────────────────┘
                     │
         ┌───────────┴───────────┐
         ▼                       ▼
┌─────────────────┐    ┌──────────────────┐
│   Local Data    │    │   Remote Data    │
│   DataStore     │    │   Supabase       │
│   SharedPrefs   │    │   (Ktor Client)  │
└─────────────────┘    └──────────────────┘
```

| Component | Technology |
|-----------|------------|
| **UI Framework** | Jetpack Compose with Material 3 |
| **Architecture** | MVVM + Repository Pattern |
| **Backend** | Supabase (PostgreSQL + Auth) |
| **Networking** | Ktor Client |
| **Local Storage** | DataStore (settings), SharedPreferences (widget) |
| **Image Loading** | Coil |
| **Async Operations** | Kotlin Coroutines & Flows |
| **Widget** | Jetpack Glance |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (Ladybug or newer)
- Android device or emulator (API 26+)
- Internet connection for first run

### Step 1: Clone the Repository
```bash
git clone https://github.com/your-repo/daily-quote.git
cd daily-quote
```

### Step 2: Open in Android Studio
1. Launch Android Studio
2. Click **File → Open**
3. Navigate to the cloned folder and click **OK**

### Step 3: Configure Supabase (Optional)
The app comes pre-configured with Supabase credentials in `Constants.kt`. For your own backend:
1. Create a project at [supabase.com](https://supabase.com)
2. Update the URL and API key in `Constants.kt`

### Step 4: Build & Run
1. Connect your Android device or start an emulator
2. Click the **Run** button (▶️) in Android Studio
3. Wait for the build to complete and the app to launch

---

## 📱 App Walkthrough

### First Launch
1. **Sign Up** - Create your account with email and password
2. **Explore** - Browse the home feed and discover quotes
3. **Personalize** - Set your preferred theme and font size in Settings

### Daily Use
1. Open the app to see the **Quote of the Day**
2. Browse by **category** or **search** for specific quotes
3. **Tap the heart** to save quotes to favorites
4. **Share** beautiful quote cards with friends

### Widget Setup
1. Long-press your home screen
2. Add the **Daily Quote widget**
3. Enjoy daily inspiration at a glance!

---

## 🔧 Key Implementation Details

| Feature | Implementation |
|---------|----------------|
| **Widget** | Built with `GlanceAppWidget` and `GlanceAppWidgetReceiver`. Updates triggered by `QuoteRepository` fetches. |
| **Quote Cards** | Uses Android `Canvas` to render styled quote images. Exports as JPEG via `FileProvider`. |
| **Theming** | Dynamic theming via `androidx.datastore`. Font scale and accent colors observed at the root `MainActivity`. |
| **Offline Mode** | Quotes cached locally. Favorites accessible even without internet. |
| **Cloud Sync** | Favorites sync automatically via Supabase when online. |

---

## 📂 Project Structure

```
app/src/main/java/com/dailyquotes/
├── data/
│   ├── model/          # Data classes (Quote, User, Collection)
│   ├── repository/     # Data access layer
│   └── remote/         # Supabase client setup
├── ui/
│   ├── screens/        # Compose screens (Home, Favorites, Profile)
│   ├── components/     # Reusable UI components
│   └── theme/          # Material 3 theming
├── widget/             # Glance widget implementation
├── notifications/      # Daily notification scheduler
└── MainActivity.kt     # App entry point
```

---

## 🛠️ AI Tools Used

This app was built with the help of AI coding assistants:
- **Claude Code** - For architecture decisions and code generation
- **Cursor** - For rapid development and debugging

---

## ⚠️ Known Limitations

- Password reset requires email verification
- Widget may take up to 15 minutes to refresh on some devices
- Offline mode shows cached quotes only

---

## 📄 License

This project is for demonstration purposes.

---

**Built with ❤️ using Jetpack Compose and Supabase**
