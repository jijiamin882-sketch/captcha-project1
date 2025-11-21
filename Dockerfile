# -------------------------------------------------------------------------
# المرحلة 1: مرحلة البناء (Build Stage)
# الهدف: تجميع الكود في ملف JAR قابل للتنفيذ باستخدام Gradle.
# -------------------------------------------------------------------------
FROM eclipse-temurin:17-jdk-focal AS builder

# تعيين مجلد العمل
WORKDIR /app

# نسخ ملفات البناء (Build files) أولاً لتحسين التخزين المؤقت لـ Docker
COPY build.gradle settings.gradle ./

# نسخ ملفات Gradle Wrapper
COPY gradlew gradlew.bat ./
COPY gradle/ /app/gradle/

# نسخ الكود المصدري
COPY src/ /app/src/

# منح الإذن للملف التنفيذي
RUN chmod +x gradlew

# بناء المشروع: يتم تنزيل جميع التبعيات وإنشاء ملف JAR.
# يتم استخدام خيار --no-daemon لبيئات البناء.
RUN ./gradlew bootJar --no-daemon

# -------------------------------------------------------------------------
# المرحلة 2: مرحلة التشغيل (Runtime Stage)
# الهدف: تشغيل ملف JAR النهائي في بيئة JDK أخف وزناً.
# -------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine

# اسم ملف JAR الذي تم إنشاؤه بواسطة Gradle في المرحلة الأولى
ARG JAR_FILE=build/libs/*.jar

# نسخ ملف JAR النهائي من مرحلة البناء
COPY --from=builder /app/${JAR_FILE} app.jar

# تعيين متغير البيئة لمنع رسالة تحذير Spring
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"

# نقطة الدخول (Entrypoint): الأمر الذي يتم تنفيذه عند تشغيل الحاوية.
# تشغيل تطبيق Spring Boot
ENTRYPOINT ["java", "-jar", "/app.jar"]

# إضافة منفذ الاستماع الافتراضي لـ Spring Boot (اختياري)
EXPOSE 8080