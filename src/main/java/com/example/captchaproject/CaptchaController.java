package com.example.captchaproject; // تأكد من مطابقة اسم الحزمة

import com.google.code.kaptcha.impl.DefaultKaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class CaptchaController {

    @Autowired
    private DefaultKaptcha captchaProducer;

    // ذاكرة تخزين مؤقتة لتخزين النص (Cache): تستخدم لتخزين CAPTCHA النصي مقابل الـ ID
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    // ----------------------------------------------------------------------
    // 1️⃣ نقطة النهاية: توليد CAPTCHA جديد
    // المسار: GET /captcha/new
    // ----------------------------------------------------------------------

    @GetMapping("/captcha/new")
    public Map<String, String> newCaptcha() throws Exception {
        String text = captchaProducer.createText();
        BufferedImage image = captchaProducer.createImage(text);
        String id = UUID.randomUUID().toString();

        // 1. تخزين النص في الذاكرة المؤقتة (cache)
        cache.put(id, text);

        // 2. كتابة الصورة كملف مؤقت في مسار /tmp/ (يعمل جيداً مع بيئات Unix/Docker)
        File output = new File("/tmp/" + id + ".png");
        output.getParentFile().mkdirs(); // للتأكد من وجود مجلد /tmp/
        ImageIO.write(image, "png", output);

        // 3. إرجاع مُعرّف CAPTCHA ورابط الصورة للمستخدم
        return Map.of(
                "captchaId", id,
                "imageUrl", "/captcha/image/" + id
        );
    }

    // ----------------------------------------------------------------------
    // 2️⃣ نقطة النهاية: جلب وعرض صورة CAPTCHA
    // المسار: GET /captcha/image/{id}
    // ----------------------------------------------------------------------

    @GetMapping(value = "/captcha/image/{id}", produces = MediaType.IMAGE_PNG_VALUE)
    public void getCaptchaImage(@PathVariable String id, HttpServletResponse response) throws IOException {

        File file = new File("/tmp/" + id + ".png");

        // التحقق من وجود الملف
        if (file.exists()) {
            response.setContentType(MediaType.IMAGE_PNG_VALUE);

            // قراءة محتوى الملف وإرساله إلى المتصفح
            try (FileInputStream fis = new FileInputStream(file)) {
                fis.transferTo(response.getOutputStream());
            }

            // (اختياري) يمكنك حذف الملف المؤقت هنا بعد إرساله
            // file.delete();

        } else {
            // إذا لم يتم العثور على الملف
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ----------------------------------------------------------------------
    // 3️⃣ نقطة النهاية: التحقق من إدخال المستخدم
    // المسار: POST /captcha/verify
    // ----------------------------------------------------------------------

    // فئة لتمثيل بيانات التحقق المُرسلة في طلب POST
    public static class VerificationRequest {
        private String captchaId;
        private String input;

        // Getters and Setters (ضرورية لقراءة بيانات JSON)
        public String getCaptchaId() { return captchaId; }
        public void setCaptchaId(String captchaId) { this.captchaId = captchaId; }
        public String getInput() { return input; }
        public void setInput(String input) { this.input = input; }
    }

    @PostMapping("/captcha/verify")
    public Map<String, Boolean> verifyCaptcha(@RequestBody VerificationRequest request) {
        String id = request.getCaptchaId();
        String userInput = request.getInput();

        // 1. جلب النص المخزن من الذاكرة المؤقتة (Cache)
        String storedText = cache.get(id);

        // 2. التحقق من وجود النص ومن تطابقه
        boolean isValid = false;

        if (storedText != null) {
            // المقارنة مع تجاهل حالة الأحرف
            isValid = storedText.equalsIgnoreCase(userInput);

            // 3. حذف النص من الذاكرة المؤقتة بعد التحقق لمنع إعادة الاستخدام
            cache.remove(id);
        }

        // 4. إرجاع نتيجة التحقق
        return Map.of("success", isValid);
    }
}