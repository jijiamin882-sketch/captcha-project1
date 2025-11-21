package com.example.captchaproject; // تأكد من مطابقة اسم الحزمة

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Properties;

@Configuration // 1. تعريف هذه الفئة كفئة إعدادات
public class KaptchaConfig {

    // 2. تعريف دالة لإنشاء Bean
    @Bean
    public DefaultKaptcha captchaProducer() {
        DefaultKaptcha k = new DefaultKaptcha();
        Properties p = new Properties();

        // إعدادات CAPTCHA (يمكنك تغييرها لاحقاً)
        p.put("kaptcha.border", "no");                      // لا يوجد حد للصورة
        p.put("kaptcha.textproducer.char.length", "5");    // طول النص: 5 أحرف
        p.put("kaptcha.textproducer.font.color", "black"); // لون الخط: أسود

        // يمكنك إضافة المزيد من الإعدادات هنا، مثل:
        // p.put("kaptcha.image.width", "120");
        // p.put("kaptcha.image.height", "40");
        // p.put("kaptcha.noise.impl", "com.google.code.kaptcha.impl.NoNoise"); // لإزالة التشويش

        k.setConfig(new Config(p));
        return k;
    }
}