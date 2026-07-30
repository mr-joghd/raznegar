<p align="center">
  <img src="assets/logo.png" alt="RazNegar" width="120"/>
</p>

<h1 align="center">🔐 رازنگار | RazNegar</h1>

<p align="center">
  <img src="https://img.shields.io/badge/version-1.4-blue?style=flat-square" />
  <img src="https://img.shields.io/badge/platform-Android-green?style=flat-square" />
  <img src="https://img.shields.io/badge/encryption-AES--256--GCM-red?style=flat-square" />
  <img src="https://img.shields.io/badge/license-MIT-orange?style=flat-square" />
  <img src="https://img.shields.io/badge/status-beta-yellow?style=flat-square" />
  <img src="https://img.shields.io/badge/made%20by-StarryNight%20Studio-purple?style=flat-square" />
</p>

---

<div dir="rtl">

## 🇮🇷 فارسی

### رازنگار چیست؟

رازنگار یک ابزار امنیتی برای **محافظت از فایل‌ها و پیام‌های شما** است.

با این برنامه می‌توانید هر نوع فایل (عکس، ویدیو، صوت یا متن) را به یک نسخه رمزنگاری‌شده تبدیل کنید؛ طوری که فقط با رمز اختصاصی خودتان قابل بازیابی باشد.

### ⚙️ چطور کار می‌کند؟

1. فایل‌ها به **داده خام** تبدیل می‌شوند (بدون هیچ نشانه‌ای از نوع محتوا)
2. با **رمز عبور + Salt تصادفی** رمزنگاری می‌شوند
3. در قالب فایل نهایی ذخیره می‌شوند

### 🔒 الگوریتم رمزنگاری

| الگوریتم | استاندارد |
|-----------|-----------|
| AES-256-GCM | رمزنگاری اصلی |
| PBKDF2 + Random Salt | مشتق‌سازی کلید |
| Secure Random IV | بردار اولیه |

### 🎭 حالت‌های خروجی

| فرمت | توضیح |
|------|-------|
| `.raz` | فرمت اختصاصی رازنگار |
| `.joghd` | فرمت جغد استودیو |
| `.star` | فرمت ستاره (StarryNight) |
| `JPG/PNG` | استتار به عنوان تصویر (Stealth Mode) |
| `MP4` | استتار به عنوان ویدیو (Stealth Mode) |

### ✨ قابلیت‌ها

- ✅ رمزنگاری آفلاین و فوق‌امن (AES-256-GCM)
- ✅ حالت مخفی‌سازی (Stealth Mode) — استتار فایل در قالب عکس یا ویدیو
- ✅ سیستم تولید رمز عبور تصادفی و امن
- ✅ پشتیبانی از انواع فایل (عکس، ویدیو، صوت، متن)
- ✅ رابط کاربری ساده و فارسی
- 🌌 Galaxy Theme

### 📦 نصب

آخرین نسخه را از [صفحه Releases](../../releases) دانلود کنید.

### 🏗️ ساخت از سورس

```bash
git clone https://github.com/StarrynightStudio/raznegar.git
cd raznegar
./gradlew assembleDebug
```

---

</div>

## 🇬🇧 English

### What is RazNegar?

RazNegar (رازنگار, meaning "Secret Writer" in Persian) is a **secure file encryption tool** for Android.

It lets you encrypt any file — photos, videos, audio, or documents — into an unreadable format that can only be recovered with your personal password.

### ⚙️ How It Works

1. Files are converted to **raw encrypted bytes** (no file type signatures remain)
2. Encrypted using **AES-256-GCM** with a password-derived key and random salt
3. Saved in your chosen output format

### 🔒 Encryption Details

| Algorithm | Purpose |
|-----------|---------|
| AES-256-GCM | Main encryption (authenticated) |
| PBKDF2 + Random Salt | Key derivation |
| Secure Random IV | Initialization vector |

> All encryption is performed **offline** — no data ever leaves your device.

### 🎭 Output Formats

| Format | Description |
|--------|-------------|
| `.raz` | RazNegar native format |
| `.joghd` | Joghd Studio format |
| `.star` | StarryNight format |
| `JPG/PNG` | Stealth mode — disguised as an image |
| `MP4` | Stealth mode — disguised as a video |

### ✨ Features

- ✅ Offline AES-256-GCM encryption
- ✅ Stealth Mode — hide files as ordinary images/videos
- ✅ Secure random password generator
- ✅ Supports all file types
- ✅ Simple Persian/English UI
- 🌌 Galaxy Theme

### 📦 Installation

Download the latest APK from the [Releases page](../../releases).

### 🏗️ Build from Source

**Prerequisites:** Android Studio Hedgehog+, JDK 17, Android SDK 34

```bash
git clone https://github.com/StarrynightStudio/raznegar.git
cd raznegar
./gradlew assembleDebug
```

### 🛡️ Security

For vulnerability reports, please read [SECURITY.md](SECURITY.md).  
**Never** open public issues for security vulnerabilities.

### 🤝 Contributing

1. Fork the repo
2. Create your branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes
4. Push and open a Pull Request

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.

---

<p align="center">
  <b>🦉 StarryNight Studio</b><br/>
  <i>کنترل کامل داده‌ها، فقط در دست خودت.</i><br/>
  <i>Complete control over your data — in your hands only.</i>
</p>
