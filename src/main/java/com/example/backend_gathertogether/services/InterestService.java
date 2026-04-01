package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.repositories.InterestRepository;
import org.springframework.stereotype.Service;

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
                .orElseThrow(() -> new RuntimeException("Interest not found"));
    }

    // Создание интереса через процедуру
    public void createInterest(String name) {

        // Проверка на уникальность
        if (interestRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Interest already exists");
        }

        // Вызов процедуры
        interestRepository.addInterest(name);
    }

    // Обновление интереса
    public Interest updateInterest(String code, Interest updated) {

        Interest interest = getInterestById(code);

        interest.setName(updated.getName());

        return interestRepository.save(interest);
    }

    // Удаление интереса
    public void deleteInterest(String code) {
        if (!interestRepository.existsById(code)) {
            throw new RuntimeException("Interest not found");
        }
        interestRepository.deleteById(code);
    }
}
