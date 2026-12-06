# LumièreTech

Android-застосунок інтернет-магазину техніки з власним сервером. Індивідуальний проєкт з курсу «Мобільний Internet, мобільні системи, сервіси та технології» (ХНУРЕ, ІТШІ_24-2).

## Можливості
- каталог із пошуком, категоріями й сторінками, картка товару з варіантами (памʼять, діагональ, версія, колір) і власними ціною, залишком та характеристиками кожного варіанта;
- кошик у локальній базі Room, обмежений залишком вибраного варіанта;
- реєстрація й вхід, оформлення замовлення, історія замовлень зі статусами;
- офлайн-режим: кеш каталогу в Room, замовлення без мережі ставляться в чергу (WorkManager) і відправляються пізніше;
- push-сповіщення про зміну статусу замовлення (Firebase Cloud Messaging);
- теми: системна, світла, темна.

## Стек
| Частина | Технології |
|---|---|
| Застосунок (`android/`) | Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room, WorkManager, Retrofit + OkHttp + kotlinx.serialization, Coil, Firebase Cloud Messaging |
| Сервер (`backend/`) | Kotlin, Spring Boot 3.5 (Web, Data JPA, Validation), Flyway (міграції V1–V9), PostgreSQL 16, Firebase Admin SDK |
| Інфраструктура | Docker (PostgreSQL), Gradle |

## Структура
```
android/   Android-застосунок (пакет ua.lumieretech.app)
backend/   Spring Boot сервер (ua.lumieretech.server), docker-compose.yml з PostgreSQL
```

## Запуск

### 1. База даних і сервер
Потрібні JDK 21 і Docker Desktop.
```powershell
cd backend
docker compose up -d        # PostgreSQL 16 (контейнер lumieretech-db)
.\gradlew bootRun           # сервер на http://localhost:8080, міграції Flyway застосовуються автоматично
```
Перевірка: `http://localhost:8080/api/products?size=2&format=json`.

### 2. Застосунок
1. Відкрий папку `android` в Android Studio і дочекайся синхронізації Gradle.
2. Запускаємо емулятор і прокидуємо порт сервера:
   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
   ```
3. Запусти застосунок (Run).

### 3. Firebase (потрібен лише для push)
Файли з ключами **не входять до репозиторію**:
- `android/app/google-services.json` — з консолі Firebase (Project settings → Your apps → Android, пакет `ua.lumieretech.app`);
- `backend/firebase-service-account.json` — ключ сервісного акаунта (Project settings → Service accounts → Generate new private key).

Без `google-services.json` застосунок не збереться (плагін Google Services його вимагає). Без `firebase-service-account.json` сервер працює, а push лише записуються в журнал.

### Зміна статусу замовлення (для перевірки push)
```powershell
Invoke-RestMethod -Method Put -Uri http://localhost:8080/api/admin/orders/1/status `
  -Headers @{"X-Admin-Key"="dev-admin-key"} -ContentType "application/json" -Body '{"status":"SHIPPED"}'
```
Статуси: NEW, CONFIRMED, SHIPPED, DELIVERED, CANCELLED. Ключ адміністратора задається змінною `ADMIN_KEY` (значення за замовчуванням `dev-admin-key` лише для локальної розробки).

## Автор
Безкровний Антон Сергійович, група ІТШІ_24-2, кафедра штучного інтелекту, ХНУРЕ.
