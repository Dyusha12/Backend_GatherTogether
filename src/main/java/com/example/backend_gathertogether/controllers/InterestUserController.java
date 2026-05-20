package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestUser;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.services.InterestUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/user-interests")
@Tag(name = "User Interests", description = "Управление интересами пользователей")
public class InterestUserController {

    private final InterestUserService interestUserService;

    public InterestUserController(InterestUserService interestUserService) {
        this.interestUserService = interestUserService;
    }

    // Добавление интереса пользователю
    @Operation(
            summary = "Добавить интерес пользователю",
            description = "Связывает пользователя с интересом"
    )
    @PostMapping
    public ResponseEntity<InterestUser> addInterestToUser( //x2
            @RequestParam String userCode,
            @RequestParam String interestCode) {

        return ResponseEntity.ok(
                interestUserService.addInterestToUser(userCode, interestCode)
        );
    }

    // Удаление интереса у пользователя
    @Operation(
            summary = "Удалить интерес пользователя",
            description = "Удаляет связь между пользователем и интересом"
    )
    @DeleteMapping
    public ResponseEntity<String> removeInterestFromUser( //x1
            @RequestParam String userCode,
            @RequestParam String interestCode) {

        interestUserService.removeInterestFromUser(userCode, interestCode);
        return ResponseEntity.ok("Interest removed from user");
    }

    // Получение интереса пользователя
    @Operation(
            summary = "Интересы пользователя",
            description = "Возвращает список интересов пользователя"
    )
    @GetMapping("/user/{userCode}")
    public List<Interest> getUserInterests(@PathVariable String userCode) { //x2
        return interestUserService.getUserInterests(userCode);
    }

    // Получение пользователей по интересу
    @Operation(
            summary = "Пользователи по интересу",
            description = "Возвращает список пользователей, имеющих данный интерес"
    )
    @GetMapping("/interest/{interestCode}")
    public List<User> getUsersByInterest(@PathVariable String interestCode) {
        return interestUserService.getUsersByInterest(interestCode);
    }
}
