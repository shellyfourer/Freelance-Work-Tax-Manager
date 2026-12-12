package com.shelly.freelancetaxmanager.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.shelly.freelancetaxmanager.dto.UserResponseDto;
import com.shelly.freelancetaxmanager.dto.UserSetupRequestDto;
import com.shelly.freelancetaxmanager.mapper.UserMapper;
import com.shelly.freelancetaxmanager.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "The current user and first-login onboarding. Login itself is Google OAuth2 (/oauth2/authorization/google), not an API endpoint.")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Finish onboarding",
            description = "Saves the user's country and currency. Can be called again later to change them. Values are not checked against ISO lists.")
    @ApiResponse(responseCode = "200", description = "Saved. Empty body.")
    @ApiResponse(responseCode = "400", description = "country or currency is blank")
    @ApiResponse(responseCode = "404", description = "No local user for this Google account")
    @PostMapping("/setup")
    public ResponseEntity<Void> setup(
            @AuthenticationPrincipal OidcUser oidcUser,
            @Valid @RequestBody UserSetupRequestDto dto
    ) {
        userService.setup(oidcUser.getSubject(), dto.country(), dto.currency());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get the current user",
            description = "The frontend calls this after login. setupComplete is false until country and currency are both set, which sends the user to onboarding.")
    @ApiResponse(responseCode = "200", description = "The current user")
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(@AuthenticationPrincipal OidcUser oidcUser) {
        UserResponseDto dto = UserMapper.toDto(userService.findByGoogleId(oidcUser.getSubject()));
        log.info("User profile fetched: {}", dto.email());
        return ResponseEntity.ok(dto);
    }
}