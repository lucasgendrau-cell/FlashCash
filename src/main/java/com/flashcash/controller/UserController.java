package com.flashcash.controller;

import com.flashcash.dto.AddFriendRequest;
import com.flashcash.dto.BankAccountResponse;
import com.flashcash.dto.IbanRequest;
import com.flashcash.dto.UserResponse;
import com.flashcash.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(authentication.getName()));
    }

    @PutMapping("/iban")
    public ResponseEntity<BankAccountResponse> updateIban(
            Authentication authentication,
            @Valid @RequestBody IbanRequest request) {
        return ResponseEntity.ok(userService.updateIban(authentication.getName(), request));
    }

    @PostMapping("/connections")
    public ResponseEntity<UserResponse> addFriend(
            Authentication authentication,
            @Valid @RequestBody AddFriendRequest request) {
        return ResponseEntity.ok(userService.addFriend(authentication.getName(), request));
    }

    @GetMapping("/connections")
    public ResponseEntity<List<UserResponse>> getFriends(Authentication authentication) {
        return ResponseEntity.ok(userService.getFriends(authentication.getName()));
    }
}
