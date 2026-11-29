# Football Analytics App

تطبيق أندرويد متكامل لتحليل مباريات كرة القدم مع تنبؤات ذكية باستخدام التعلم الآلي.

## المميزات الرئيسية

### 📊 البيانات الحية
- **مباريات مباشرة** مع تحديثات فورية
- **ترتيب الدوريات** وجداول المباريات
- **إحصائيات الفرق واللاعبين** المفصلة
- **مواجهات مباشرة** (Head-to-Head)

### 🤖 التنبؤات الذكية (ML)
- **نموذج Poisson** لحساب احتمالات النتائج
- **تحليل الفورما** لآخر 10 مباريات
- **عوامل متعددة**: قوة الهجوم/الدفاع، أفضلية الملعب، الفورما الحديثة
- **مستوى ثقة** لكل تنبؤ

### 🔔 الإشعارات
- تنبيهات للأهداف والبطاقات
- بداية ونهاية المباريات
- جدولة تلقائية مع WorkManager

### 🎨 واجهة حديثة
- **Jetpack Compose** مع Material 3
- دعم الوضع الداكن/الفاتح
- RTL كامل للعربية
- رسوم بيانية تفاعلية

## التقنيات المستخدمة

| الطبقة | التقنيات |
|----------|----------|
| **UI** | Jetpack Compose, Material 3, Navigation Compose |
| **Architecture** | Clean Architecture, MVVM, Repository Pattern |
| **DI** | Hilt (Dagger) |
| **Network** | Retrofit, OkHttp, Moshi |
| **Database** | Room, DataStore |
| **Async** | Kotlin Coroutines, Flow |
| **Images** | Coil |
| **ML** | TensorFlow Lite (للنماذج المدربة مسبقاً) |
| **Charts** | MPAndroidChart |
| **Background** | WorkManager |
| **Testing** | JUnit, Mockito, Espresso, Compose Testing |

## APIs المستخدمة

1. **Football-Data.org** (رئيسي) - بيانات رسمية للدوريات الكبرى
2. **TheSportsDB** (احتياطي) - تغطية أوسع مجاناً

## المتطلبات

- Android Studio Koala (2024.1.1) أو أحدث
- JDK 17
- Android SDK 34
- Min SDK 26 (Android 8.0)

## الإعداد والتشغيل

### 1. الحصول على مفاتيح API

```bash
# Football-Data.org (مجاني - 10 طلب/دقيقة)
# سجل في https://www.football-data.org/client/register

# TheSportsDB (مجاني بالكامل)
# لا يحتاج مفتاح، لكن يمكن الحصول عليه من https://www.thesportsdb.com/api.php
```

### 2. تعيين متغيرات البيئة

```bash
# Linux/Mac
export FOOTBALL_DATA_API_KEY="your_key_here"
export API_FOOTBALL_KEY="your_rapidapi_key_here"

# Windows (PowerShell)
$env:FOOTBALL_DATA_API_KEY="your_key_here"
$env:API_FOOTBALL_KEY="your_rapidapi_key_here"
```

أو أضفها في `local.properties`:
```properties
FOOTBALL_DATA_API_KEY=your_key_here
API_FOOTBALL_KEY=your_rapidapi_key_here
```

### 3. بناء وتشغيل المشروع

```bash
# فتح المشروع في Android Studio
# أو من سطر الأوامر:
./gradlew assembleDebug
./gradlew installDebug
```

## هيكل المشروع

```
FootballAnalyticsApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/footballanalytics/
│   │   │   ├── data/
│   │   │   │   ├── api/              # واجهات Retrofit
│   │   │   │   ├── model/            # نماذج البيانات (API)
│   │   │   │   └── repository/       # تنفيذ المستودعات
│   │   │   ├── domain/
│   │   │   │   ├── model/            # نماذج المجال (Domain)
│   │   │   │   ├── repository/       # واجهات المستودعات
│   │   │   │   └── usecase/          # حالات الاستخدام
│   │   │   ├── presentation/
│   │   │   │   ├── ui/               # شاشات Compose
│   │   │   │   │   ├── home/
│   │   │   │   │   ├── matches/
│   │   │   │   │   ├── teams/
│   │   │   │   │   ├── navigation/
│   │   │   │   │   └── theme/
│   │   │   │   ├── viewmodel/        # ViewModels
│   │   │   │   └── notification/     # Workers والإشعارات
│   │   │   ├── di/                   # وحدات Hilt
│   │   │   └── FootballAnalyticsApplication.kt
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/libs.versions.toml
```

## خوارزمية التنبؤ

التطبيق يستخدم نموذج **Poisson Distribution** مع العوامل التالية:

```kotlin
// قوة الفريق = (معدل الأهداف / معدل الدوري) مع تطبيع
val attackStrength = (teamGoalsScored / matches) / leagueAverage
val defenseStrength = leagueAverage / (teamGoalsConceded / matches)

// توقع الأهداف
lambdaHome = homeAttack * awayDefense * (1 + homeAdvantage)
lambdaAway = awayAttack * homeDefense * (1 - homeAdvantage * 0.5)

// احتمالات النتيجة
P(home wins) = Σ P(home=h) * P(away=a) for h > a
P(draw)      = Σ P(home=h) * P(away=a) for h = a
P(away wins) = Σ P(home=h) * P(away=a) for h < a
```

### عوامل التنبؤ المضمنة:
1. **قوة الهجوم المنزلي/الضيف**
2. **قوة الدفاع المنزلي/الضيف**
3. **أفضلية الملعب** (~15%)
4. **الفورما الحديثة** (آخر 10 مباريات موزونة)
5. **السجل التاريخي** (Head-to-Head)

## الترخيص

هذا المشروع للأغراض التعليمية والبحثية فقط. لا علاقة له بالمراهنات أو القمار.

## المساهمة

المساهمات مرحبة! يرجى:
1. عمل Fork للمشروع
2. إنشاء فرع للميزة الجديدة
3. عمل Commit للتغييرات
4. فتح Pull Request

## الدعم

للأسئلة والمشاكل، يرجى فتح Issue في المستودع.

---

**ملاحظة أكاديمية**: هذا التمرين يهدف لتوضيح مفاهيم:
- Clean Architecture في أندرويد
- التكامل مع APIs خارجية
- نمذجة إحصائية بسيطة للتنبؤ
- Jetpack Compose الحديث
- Dependency Injection مع Hilt
- العمل في الخلفية مع WorkManager