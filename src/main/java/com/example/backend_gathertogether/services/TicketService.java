package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.Ticket;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.TicketRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TicketService {
    @Value("${qr.secret-key}")
    private String secretKey;

    private final TicketRepository ticketRepository;
    private final EventSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository,
                         EventSessionRepository sessionRepository,
                         UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    // Получение всех билетов
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    // Получение билета по идентификатору
    public Ticket getTicketById(String id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
    }

    // Получение билетов пользователя
    public List<Ticket> getTicketsByUser(String userCode) {
        if (!userRepository.existsById(userCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return ticketRepository.findByUser_UserCode(userCode);
    }

    // Создание нового билета
    @Transactional
    public List<Ticket> createTicket(String sessionCode, String userCode, int quantity) {

        // Получение сессии по идентификатору
        EventSession session = sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        // Получение пользователя по идентификатору
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Проверка доступного количества билетов
        if (session.getTicketsAvailable() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough tickets available");
        }

        // Получение уже купленных билетов пользователя
        List<Ticket> existingTickets = ticketRepository.findByUserUserCodeAndSessionSessionCode(userCode, sessionCode);

        // Проверка лимита билетов на пользователя
        if (existingTickets.size() + quantity > 10) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Limit exceeded: max 10 tickets per session");
        }

        // Проверка входного количества билетов
        if (quantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be >= 0");
        }

        List<Ticket> result = new ArrayList<>();

        // Создание билетов
        for (int i = 0; i < quantity; i++) {
            // Генерация уникального кода билета
            String ticketCode = ("TCKT_" + UUID.randomUUID())
                    .replace("-", "")
                    .substring(0, 20);

            // Формирование полезной нагрузки для QR
            String payload = "TICKET:" + ticketCode +
                    "|SESSION:" + sessionCode +
                    "|USER:" + userCode;

            // Подпись для защиты от подделки
            String signature = sign(payload);

            // Итоговые данные QR
            String qrPayload = payload + "|SIGN:" + signature;

            // Генерация QR-кода
            byte[] qrCode = generateQr(qrPayload);

            // Создание сущности билета
            Ticket ticket = new Ticket();
            ticket.setTicketCode(ticketCode);
            ticket.setSession(session);
            ticket.setUser(user);
            ticket.setQrCode(qrCode);
            ticket.setDateCreation(LocalDateTime.now());

            try {
                result.add(ticketRepository.save(ticket));
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create ticket", ex);
            }
        }

        // Уменьшение доступных мест
        session.setTicketsAvailable(session.getTicketsAvailable() - quantity);
        return result;
    }

    // Удаление билета
    @Transactional
    public void deleteTicket(String ticketCode) {
        // Получение билета по идентификатору
        Ticket ticket = getTicketById(ticketCode);

        // Проверка существования сессии
        sessionRepository.findById(ticket.getSession().getSessionCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));
        EventSession session = ticket.getSession();

        // Возврат билета в доступные места
        session.setTicketsAvailable(session.getTicketsAvailable() + 1);

        // Удаление билета
        ticketRepository.delete(ticket);
    }

    // Получение билетов пользователя на сессии
    public List<Ticket> getTicketsByUserAndSession(String userCode, String sessionCode) {
        // Проверка существования пользователя
        userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Проверка существования сессии
        sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));
        return ticketRepository.findByUserUserCodeAndSessionSessionCode(userCode, sessionCode);
    }

    // Проверка QR-кода билета
    public Ticket validateQrCode(byte[] qrCode) {
        try {
            // Преобразование изображения QR-кода
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(qrCode));
            if (image == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image");
            }

            // Декодирование QR-кода
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = new MultiFormatReader().decode(bitmap);

            String data = result.getText();
            String ticketCode = null;
            String sessionCode = null;
            String userCode = null;
            String sign = null;

            // Парсинг QR данных
            for (String part : data.split("\\|")) {
                part = part.trim();
                if (part.startsWith("TICKET:")) {
                    ticketCode = part.substring(7);
                } else if (part.startsWith("SESSION:")) {
                    sessionCode = part.substring(8);
                } else if (part.startsWith("USER:")) {
                    userCode = part.substring(5);
                } else if (part.startsWith("SIGN:")) {
                    sign = part.substring(5);
                }
            }

            // Проверка обязательных данных QR-кода
            if (ticketCode == null || sessionCode == null || userCode == null || sign == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "QR missing required fields");
            }

            // Получение билета по коду
            Ticket ticket = ticketRepository.findByTicketCode(ticketCode)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid ticket"));

            // Формирование данных для проверки подписи
            String rawData = "TICKET:" + ticketCode
                    + "|SESSION:" + sessionCode
                    + "|USER:" + userCode;
            String expectedSign = sign(rawData);

            // Проверка подписи QR-кода
            if (!expectedSign.equals(sign)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid QR signature");
            }

            // Проверка повторного использования QR-кода
            if (Boolean.TRUE.equals(ticket.getUsedQr())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket already used");
            }

            // Обновление статуса использования QR-кода
            ticket.setUsedQr(true);
            return ticketRepository.save(ticket);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "QR validation failed: " + e.getMessage());
        }
    }

    // Генерация изображения QR-кода
    private byte[] generateQr(String data) {
        try {
            // Создание QR-кода
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();

            // Преобразование QR-кода в PNG
            MatrixToImageWriter.writeToStream(matrix, "PNG", stream);
            return stream.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "QR generation failed");
        }
    }

    // Создание подписи QR-кода
    private String sign(String data) {
        try {
            // Создание SHA-256 хеша
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((data + secretKey).getBytes());
            StringBuilder sb = new StringBuilder();

            // Преобразование хеша в строку
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Signature error");
        }
    }

}