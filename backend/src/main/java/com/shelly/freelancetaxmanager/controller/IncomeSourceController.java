package com.shelly.freelancetaxmanager.controller;

import com.shelly.freelancetaxmanager.dto.IncomeSourceRequestDto;
import com.shelly.freelancetaxmanager.dto.IncomeSourceResponseDto;
import com.shelly.freelancetaxmanager.entity.IncomeSource;
import com.shelly.freelancetaxmanager.entity.User;
import com.shelly.freelancetaxmanager.mapper.IncomeSourceMapper;
import com.shelly.freelancetaxmanager.service.IncomeSourceService;
import com.shelly.freelancetaxmanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clients", description = "A client is who the user gets paid by (entity: IncomeSource). Its payment type decides how income records are validated.")
@RestController
@RequestMapping("/api/clients")
public class IncomeSourceController {

    private final IncomeSourceService incomeSourceService;
    private final UserService userService;

    public IncomeSourceController(IncomeSourceService incomeSourceService, UserService userService) {
        this.incomeSourceService = incomeSourceService;
        this.userService = userService;
    }

    @Operation(summary = "Create a client",
            description = """
                    HOURLY: hourlyRate is required and must be positive.
                    FIXED: hourlyRate is ignored and stored as null.""")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Validation failed, or HOURLY without a positive hourlyRate (\"Invalid input\")")
    @PostMapping
    public ResponseEntity<IncomeSourceResponseDto> createIncomeSource(
            @Valid @RequestBody IncomeSourceRequestDto incomeSourceRequestDto,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeSource entity = IncomeSourceMapper.toEntity(incomeSourceRequestDto);
        IncomeSource result = incomeSourceService.createIncomeSource(entity, user);
        return ResponseEntity.status(201).body(IncomeSourceMapper.toDto(result));
    }

    @Operation(summary = "Update a client", description = "Replaces all fields. Existing income records are not re-validated.")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Validation failed, or HOURLY without a positive hourlyRate")
    @ApiResponse(responseCode = "404", description = "The client does not exist or belongs to another user")
    @PutMapping("/{id}")
    public ResponseEntity<IncomeSourceResponseDto> updateIncomeSource(
            @PathVariable Long id,
            @Valid @RequestBody IncomeSourceRequestDto incomeSourceRequestDto,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeSource entity = IncomeSourceMapper.toEntity(incomeSourceRequestDto);
        entity.setSourceId(id);
        IncomeSource result = incomeSourceService.updateIncomeSource(entity, user);
        return ResponseEntity.ok(IncomeSourceMapper.toDto(result));
    }

    @Operation(summary = "Delete a client",
            description = "Known issue: a client that still has income records cannot be deleted and returns 500 (no cascade, no 409 handler).")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "The client does not exist or belongs to another user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncomeSource(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        incomeSourceService.deleteIncomeSource(id, user);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get one client")
    @ApiResponse(responseCode = "200", description = "The client")
    @ApiResponse(responseCode = "404", description = "The client does not exist or belongs to another user")
    @GetMapping("/{id}")
    public ResponseEntity<IncomeSourceResponseDto> getIncomeSourceById(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeSource result = incomeSourceService.getIncomeSourceById(id, user);
        return ResponseEntity.ok(IncomeSourceMapper.toDto(result));
    }

    @Operation(summary = "List the current user's clients")
    @ApiResponse(responseCode = "200", description = "The clients (empty list if none)")
    @GetMapping
    public ResponseEntity<List<IncomeSourceResponseDto>> getIncomeSourcesByUser(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        List<IncomeSourceResponseDto> result = incomeSourceService.getIncomeSourcesByUser(user)
                .stream()
                .map(IncomeSourceMapper::toDto)
                .toList();
        return ResponseEntity.ok(result);
    }

    private User getUser(OidcUser oidcUser) {
        return userService.findByGoogleId(oidcUser.getSubject());
    }
}