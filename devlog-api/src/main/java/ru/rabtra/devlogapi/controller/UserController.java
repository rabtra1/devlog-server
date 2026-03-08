package ru.rabtra.devlogapi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rabtra.devlogapi.dto.response.UserResponse;
import ru.rabtra.devlogapi.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id){
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/telegram/{telegramId}")
    public ResponseEntity<UserResponse> getUserByTelegramId(@PathVariable Long telegramId){
        return ResponseEntity.ok(userService.findByTelegramId(telegramId));
    }

}
