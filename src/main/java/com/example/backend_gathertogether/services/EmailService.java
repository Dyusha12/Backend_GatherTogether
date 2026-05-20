package com.example.backend_gathertogether.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Отправка письма с кодом подтверждения
    public String sendConfirmationCode(String to) throws MessagingException {
        String code = generateCode(); // Генерация кода подтверждения
        MimeMessage message = mailSender.createMimeMessage(); // Создание сообщения

        // Настройка параметров письма
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);
        helper.setSubject("Код подтверждения");

        // Формирование HTML-содержимого письма
        String html = """
                <div style="
                    font-family: Arial, sans-serif;
                    padding: 20px;
                    line-height: 1.5;
                ">
                    <h2>Подтверждение действия</h2>

                    <p>Ваш код подтверждения:</p>

                    <div style="
                        font-size: 32px;
                        font-weight: bold;
                        margin: 20px 0;
                        letter-spacing: 4px;
                    ">
                        %s
                    </div>

                    <p>
                        Если вы не запрашивали код —
                        просто проигнорируйте это письмо.
                    </p>
                </div>
                """.formatted(code);

        // Установка HTML-текста письма
        helper.setText(html, true);

        // Отправка письма
        mailSender.send(message);
        return code;
    }

    // Генерация кода подтверждения
    private String generateCode() {
        SecureRandom random = new SecureRandom(); // Создание генератора случайных чисел
        int code = 100000 + random.nextInt(900000); // Формирование случайного кода
        return String.valueOf(code);
    }
}
