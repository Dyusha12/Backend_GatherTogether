package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.repositories.InterestRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InterestService {

    private final InterestRepository interestRepository;

    public InterestService(InterestRepository interestRepository) {
        this.interestRepository = interestRepository;
    }

    // Получение всех интересов
    public List<Interest> getAllInterests() {
        return interestRepository.findAll();
    }

    // Получение интереса по ID
    public Interest getInterestById(String code) {
        return interestRepository.findById(code)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Interest not found"));
    }

    // Создание интереса через процедуру
    public void createInterest(String name) {

        // Проверка на уникальность
        if (interestRepository.findByName(name).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Interest already exists");
        }

        try {
            // Получение следующего номера интереса
            int nextNumber = interestRepository.findAll()
                    .stream()
                    .map(Interest::getCode)
                    .filter(code -> code.startsWith("NTRST"))
                    .map(code -> code.substring(5))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода интереса
            String newInterestCode = "NTRST" + nextNumber;

            // Создание нового интереса
            Interest interest = new Interest();

            interest.setCode(newInterestCode);
            interest.setName(name);

            // Сохранение интереса
            interestRepository.save(interest);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create interest", ex);
        }
    }

    // Обновление интереса
    public Interest updateInterest(String code, Interest updated) {

        Interest interest = getInterestById(code);
        String newName = updated.getName().trim();

        // Проверка на дубликат
        if (!newName.equals(interest.getName()) &&
                interestRepository.findByName(newName).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interest with this name already exists"
            );
        }

        interest.setName(newName);
        try {
            return interestRepository.save(interest);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update interest", ex);
        }
    }

    // Удаление интереса
    public void deleteInterest(String code) {
        if (!interestRepository.existsById(code)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Interest not found");
        }
        interestRepository.deleteById(code);
    }
}
