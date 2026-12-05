# Online Shop — فاز ۱، بخش دوم (پیاده‌سازی)
## توسط ستایش حاجی اسفندیاری و نگار کاظمی

پیاده‌سازی لایه‌ای فروشگاه اینترنتی بر اساس مدل `Domain_Model_Concise.md`.

## اجرا

**IntelliJ IDEA:** پوشهٔ `online-shop` را با *File → Open* باز کنید (به‌عنوان پروژهٔ Maven شناخته می‌شود) و کلاس `org.example.Main` را اجرا کنید.


**خط فرمان (JDK 17 یا بالاتر و Maven):**

```bash
mvn package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

یا بدون ساختن jar: `mvn compile exec:java`

## حساب‌های نمونه

| نقش | ایمیل | رمز |
|---|---|---|
| مدیر | `admin@shop.com` | `admin1234` |
| مشتری | `customer@shop.com` | `customer123` |

## ساختار

```
src/main/java/org/example/
├── Main.java          نقطهٔ ورود، ساخت وابستگی‌ها و داده‌های اولیه
├── cli/               ShopCli
├── model/             Entityها، Value Objectها و Enumها
└── service/           سرویس‌ها، ProfileView، PublicReviewView، درگاه پرداخت
```

درگاه پرداخت شبیه‌سازی‌شده است و هر پرداخت با احتمال ۳۰٪ ناموفق می‌شود تا سناریوی پرداخت مجدد قابل آزمایش باشد.
