# 🔐 Security Policy — RazNegar | رازنگار

## Supported Versions | نسخه‌های پشتیبانی‌شده

| Version | Supported |
|---------|-----------|
| 1.4.x   | ✅ Yes     |
| < 1.4   | ❌ No      |

---

## Reporting a Vulnerability | گزارش آسیب‌پذیری

**🇮🇷 فارسی:**  
لطفاً مشکلات امنیتی را **هرگز** به صورت عمومی در Issues مطرح نکنید.  
برای گزارش آسیب‌پذیری، از طریق دایرکت کانال StarryNight Studio اقدام کنید.

**🇬🇧 English:**  
Please **do NOT** open public GitHub issues for security vulnerabilities.  
Contact us privately via the StarryNight Studio channel direct message.

We'll acknowledge your report within **48 hours** and aim to release a patch within **7 days** for critical issues.

---

## Scope | محدوده

- Weaknesses in AES-256-GCM implementation
- Key derivation flaws (PBKDF2 / Salt)
- Plaintext leakage in Stealth Mode
- Unauthorized file access or recovery without password

## Out of Scope

- Issues in Android OS or device firmware
- UI/UX bugs (use regular Issues)
- Forgotten passwords (by design — no recovery without password)

---

## Cryptographic Design Note

RazNegar uses AES-256-GCM with PBKDF2-derived keys and per-file random salts.  
**There is no password recovery mechanism by design.**  
If you lose your password, the encrypted data cannot be recovered.
