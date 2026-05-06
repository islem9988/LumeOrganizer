# LumeOrganizer

<div align="center">

[العربية](#النسخة-العربية) | [English](#english-version)

**A beautiful, open-source Android productivity & life organizer app built with Jetpack Compose**

![Platform](https://img.shields.io/badge/Platform-Android-green.svg)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange.svg)
![Language](https://img.shields.io/badge/Language-Kotlin-blue.svg)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-purple.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

</div>

---

## النسخة العربية

### وصف المشروع

**LumeOrganizer** هو تطبيق أندرويد مفتوح المصدر لإنتاجية وتنظيم حياتك اليومية. يجمع بين إدارة المهام، المشاريع، العادات، الملاحظات، والأفكار في واجهة أنيقة وبسيطة مبنية بـ **Jetpack Compose**.

التطبيق مصمم ليكون بديلًا مجانيًا ومفتوح المصدر لتطبيقات الإنتاجية المدفوعة، مع التركيز على الخصوصية (كل البيانات تُخزَّن محليًا على جهازك).

### المميزات

| الميزة | الوصف |
|--------|-------|
| المهام | إنشاء، تعديل، وإدارة المهام مع أولويات وحالات مختلفة وتذكيرات |
| المشاريع | تنظيم المشاريع مع تتبع الحالة والمهام المرتبطة بها |
| الأفكار | تسجيل الأفكار وتتبع حالتها (جديدة، قيد التطوير، مُنفَّذة) |
| العادات | بناء وتتبع العادات اليومية |
| الملاحظات | كتابة وتنظيم الملاحظات السريعة |
| المواعيد | جدولة وإدارة المواعيد مع تذكيرات |
| بومودورو | مؤقت بومودورو للتركيز والإنتاجية |
| الإنجازات | نظام تحفيزي مع إنجازات تتبع تقدمك |
| الأصناف | تنظيم كل شيء باستخدام الأصناف المخصصة |
| الإحصائيات | لوحة تحليلات لعرض إنتاجيتك |
| أصوات الطبيعة | أصوات خلفية للاسترخاء والتركيز |
| البحث الشامل | بحث في جميع المحتويات دفعة واحدة |
| التصدير والاستيراد | تصدير واستيراد بياناتك بصيغة JSON للنسخ الاحتياطي |
| الوضع الليلي | دعم الوضع الفاتح والداكن |
| يعمل بدون إنترنت | كل شيء يعمل بدون اتصال بالإنترنت |

### التقنيات المستخدمة

- **Kotlin** — لغة البرمجة الأساسية
- **Jetpack Compose** — واجهة المستخدم الحديثة
- **Material 3** — تصميم عصري وأنيق
- **Room Database** — تخزين البيانات محليًا
- **Hilt** — حقن التبعية (Dependency Injection)
- **DataStore** — حفظ التفضيلات والإعدادات
- **WorkManager** — إدارة التذكيرات في الخلفية
- **Navigation Compose** — التنقل بين الشاشات
- **Coil** — تحميل الصور
- **Gson** — تصدير واستيراد البيانات بصيغة JSON
- **Clean Architecture** — تنظيم الكود بشكل احترافي (Data → Domain → Presentation)
- **MVVM** — نمط هندسي للواجهة

### متطلبات التثبيت

- Android Studio Meerkup أو أحدث
- JDK 17
- Android SDK 36 (Compile SDK)
- الحد الأدنى: Android 8.0 (API 26)

### خطوات التثبيت

1. **استنساخ المشروع:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/LumeOrganizer.git
   cd LumeOrganizer
   ```

2. **افتح المشروع في Android Studio**

3. **قم بمزامنة Gradle** — سيفتح Android Studio مزامنة Gradle تلقائيًا

4. **بناء وتشغيل:**
   - على جهاز محاكاة: اختر الجهاز واضغط **Run**
   - على جهاز حقيقي: فعّل **USB Debugging** وصِل جهازك واضغط **Run**

### بناء نسخة Release

```bash
./gradlew assembleRelease
```

> **ملاحظة:** لبناء نسخة مُوقَّعة، أضف إعدادات التوقيع في `gradle.properties`:
> ```properties
> lume.keystore.file=/path/to/your/keystore.jks
> lume.keystore.password=your_store_password
> lume.key.alias=your_key_alias
> lume.key.password=your_key_password
> ```

### المساهمة

نرحب بجميع المساهمات! إذا وجدت مشكلة أو لديك فكرة لتحسين التطبيق:

1. أنشئ **Issue** جديد لوصف المشكلة أو الاقتراح
2. أو أنشئ **Pull Request** مباشرة بالتغييرات

### التواصل

إذا كان لديك أي استفسار أو اقتراح، لا تتردد في فتح issue على GitHub.

### الرخصة

هذا المشروع مرخّص بموجب رخصة MIT — انظر ملف [LICENSE](LICENSE) للتفاصيل.

---

## English Version

### Description

**LumeOrganizer** is a free, open-source Android productivity and life organizer app. It combines task management, projects, habits, notes, and ideas into a beautiful, simple interface built with **Jetpack Compose**.

The app is designed as a free and open-source alternative to paid productivity apps, with a strong focus on **privacy** — all data is stored locally on your device.

### Features

| Feature | Description |
|---------|-------------|
| Tasks | Create, edit, and manage tasks with priorities, statuses, and reminders |
| Projects | Organize projects with status tracking and linked tasks |
| Ideas | Capture ideas and track their status (New, In Progress, Done) |
| Habits | Build and track daily habits |
| Notes | Write and organize quick notes |
| Appointments | Schedule and manage appointments with reminders |
| Pomodoro | Focus timer based on the Pomodoro technique |
| Achievements | Gamified achievement system to track your progress |
| Categories | Organize everything using custom categories |
| Analytics | Dashboard with productivity insights and statistics |
| Nature Sounds | Relaxing background sounds for focus and relaxation |
| Global Search | Search across all your content in one place |
| Export & Import | Backup and restore your data as JSON |
| Dark Mode | Light and dark theme support |
| Offline | Everything works without an internet connection |

### Screens

```
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│   Home Screen   │  │  Tasks Screen   │  │ Projects Screen │
│  Quick Actions  │  │  Task Lists     │  │  Project Cards  │
│  Daily Stats    │  │  Priority Dots  │  │  Status Badges  │
│  Animated BG    │  │  Filter/Sort    │  │  Linked Tasks   │
└─────────────────┘  └─────────────────┘  └─────────────────┘
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│ Pomodoro Screen │  │ Analytics Screen│  │   Settings      │
│  Focus Timer    │  │  Charts & Stats │  │  Theme Toggle   │
│  Session Count  │  │  Task Breakdown │  │  Data Export    │
│  Break Timer    │  │  Habit Streaks  │  │  Notifications  │
└─────────────────┘  └─────────────────┘  └─────────────────┘
```

### Tech Stack

- **Kotlin** — Primary programming language
- **Jetpack Compose** — Modern declarative UI
- **Material 3** — Clean, modern design system
- **Room Database** — Local data persistence
- **Hilt** — Dependency injection
- **DataStore** — Preferences and settings storage
- **WorkManager** — Background task scheduling for reminders
- **Navigation Compose** — Screen navigation
- **Coil** — Image loading
- **Gson** — JSON export/import
- **Clean Architecture** — Organized codebase (Data → Domain → Presentation)
- **MVVM Pattern** — Architecture pattern for UI layer

### Requirements

- Android Studio Meerkup or later
- JDK 17
- Android SDK 36 (Compile SDK)
- Minimum: Android 8.0 (API 26)

### Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/LumeOrganizer.git
   cd LumeOrganizer
   ```

2. **Open the project in Android Studio**

3. **Sync Gradle** — Android Studio will prompt you to sync automatically

4. **Build and Run:**
   - On Emulator: Select a device and press **Run**
   - On Physical Device: Enable **USB Debugging**, connect your device, and press **Run**

### Building a Release APK

```bash
./gradlew assembleRelease
```

> **Note:** To build a signed release, add your signing config in `gradle.properties`:
> ```properties
> lume.keystore.file=/path/to/your/keystore.jks
> lume.keystore.password=your_store_password
> lume.key.alias=your_key_alias
> lume.key.password=your_key_password
> ```

### Project Structure

```
app/src/main/java/com/lume/organizer/
├── data/
│   ├── local/          # Room database, DAOs, entities, converters
│   ├── model/          # Data models and enums
│   ├── preferences/    # DataStore preferences
│   └── repository/     # Data repositories
├── di/                 # Hilt dependency injection modules
├── notification/       # Notification helpers and receivers
├── presentation/
│   ├── navigation/     # Navigation graph and screen definitions
│   ├── screens/        # Compose UI screens and ViewModels
│   ├── theme/          # Material theme (colors, typography)
│   └── utils/          # UI utilities
└── util/               # General utilities (export/import, etc.)
```

### Contributing

Contributions are welcome! If you find a bug or have a feature suggestion:

1. Open a new **Issue** to describe the problem or idea
2. Or submit a **Pull Request** with your changes

### Contact

If you have any questions or suggestions, feel free to open an issue on GitHub.

### License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
