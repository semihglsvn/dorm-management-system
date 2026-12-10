package com.yurt_yonetim_api.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    public boolean sendStudentAccountCredentials(
            String toEmail,
            String fullName,
            String username,
            String studentNumber,
            String rawPassword
    ) {
        SimpleMailMessage message = new SimpleMailMessage();
        applyFrom(message);
        message.setTo(toEmail);
        message.setSubject("Yurt Yönetim Sistemi - Öğrenci Hesabınız Oluşturuldu");
        message.setText("""
                Merhaba %s,

                Yurt Yönetim Sistemi için öğrenci hesabınız personel tarafından oluşturulmuştur.

                Giriş Bilgileriniz:
                - Kullanıcı Adı: %s
                - Öğrenci Numarası: %s
                - E-posta: %s
                - Geçici Şifre: %s

                Güvenliğiniz için ilk girişinizden sonra şifrenizi değiştirmeniz önerilir.
                """.formatted(fullName, username, studentNumber, toEmail, rawPassword));

        return sendSafely(message, toEmail);
    }

    public boolean sendPasswordResetToken(String toEmail, String fullName, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        applyFrom(message);
        message.setTo(toEmail);
        message.setSubject("Yurt Yönetim Sistemi - Şifre Sıfırlama Kodu");
        message.setText("""
                Merhaba %s,

                Şifrenizi sıfırlamak için bir istek aldık. Aşağıdaki şifre sıfırlama kodunu/belirtecini kullanarak yeni şifrenizi belirleyebilirsiniz:

                Sıfırlama Kodu: %s

                Bu kod 30 dakika boyunca geçerlidir. Eğer bu talebi siz yapmadıysanız bu e-postayı dikkate almayınız.
                """.formatted(fullName, token));

        return sendSafely(message, toEmail);
    }

    private void applyFrom(SimpleMailMessage message) {
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
    }

    private boolean sendSafely(SimpleMailMessage message, String recipient) {
        try {
            mailSender.send(message);
            return true;
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", recipient, ex.getMessage());
            return false;
        }
    }
}