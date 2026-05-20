package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.services.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gather-together/email-auth")
@Tag(name = "Email Authentication", description = "Отправка email-кодов подтверждения")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // Отправка кода на email
    @Operation(
            summary = "Отправить код подтверждения на email",
            description = "Генерирует и отправляет код подтверждения на указанный email пользователя"
    )
    @PostMapping("/send-code")
    public String sendCode(@RequestParam String email) throws MessagingException { //x2
        return emailService.sendConfirmationCode(email);
    }
}
