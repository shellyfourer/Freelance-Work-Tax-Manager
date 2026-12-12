package com.shelly.freelancetaxmanager.controller;

import com.shelly.freelancetaxmanager.dto.IncomeRecordRequestDto;
import com.shelly.freelancetaxmanager.dto.IncomeRecordResponseDto;
import com.shelly.freelancetaxmanager.entity.IncomeRecord;
import com.shelly.freelancetaxmanager.entity.User;
import com.shelly.freelancetaxmanager.mapper.IncomeRecordMapper;
import com.shelly.freelancetaxmanager.service.IncomeRecordService;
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

@Tag(name = "Income records", description = "A single payment received from a client. Each record belongs to the logged-in user and to one of their clients.")
@RestController
@RequestMapping("/api/income-records") //has to be plural following REST principles

public class IncomeRecordController {

    private final IncomeRecordService incomeRecordService;
    private final UserService userService;

    public IncomeRecordController(IncomeRecordService incomeRecordService, UserService userService) {
        this.incomeRecordService = incomeRecordService;
        this.userService = userService;
    }

    @Operation(summary = "Create an income record",
            description = """
                    Links the record to one of the caller's clients (incomeSourceId).
                    HOURLY client: hoursWorked is required and amount must equal hoursWorked x hourlyRate (tolerance 0.01).
                    FIXED client: hoursWorked is ignored and stored as null.""")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Validation failed, or the hourly amount does not match hours x rate (\"Invalid input\")")
    @ApiResponse(responseCode = "404", description = "The client does not exist or belongs to another user")
    @PostMapping //following REST principles, the creation endpoint is not supposed to have a sep path
    public ResponseEntity<IncomeRecordResponseDto> createIncomeRecord(
            @Valid @RequestBody IncomeRecordRequestDto incomeRecordRequestDto,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeRecord entity = IncomeRecordMapper.toEntity(incomeRecordRequestDto);
        IncomeRecord result = incomeRecordService.createIncomeRecord(entity, incomeRecordRequestDto.incomeSourceId(), user);
        return ResponseEntity.status(201).body(IncomeRecordMapper.toDto(result));
    }

    @Operation(summary = "Update an income record", description = "Replaces all fields. Same rules as create.")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Validation failed, or the hourly amount does not match hours x rate")
    @ApiResponse(responseCode = "404", description = "The record or the client does not exist or belongs to another user")
    @PutMapping("/{id}")
    public ResponseEntity<IncomeRecordResponseDto> updateIncomeRecord(
            @PathVariable Long id, //we use this because the request dto doesn't have an id, so we need to pass it in manually with a pathvariable
            @Valid @RequestBody IncomeRecordRequestDto incomeRecordRequestDto,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeRecord entity = IncomeRecordMapper.toEntity(incomeRecordRequestDto);
        entity.setIncomeId(id);
        IncomeRecord result = incomeRecordService.updateIncomeRecord(entity, incomeRecordRequestDto.incomeSourceId(), user);
        return ResponseEntity.ok(IncomeRecordMapper.toDto(result));
    }

    @Operation(summary = "Delete an income record")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "The record does not exist or belongs to another user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncomeRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        incomeRecordService.deleteIncomeRecord(id, user);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get one income record")
    @ApiResponse(responseCode = "200", description = "The record")
    @ApiResponse(responseCode = "404", description = "The record does not exist or belongs to another user")
    @GetMapping("/{id}")
    public ResponseEntity<IncomeRecordResponseDto> getIncomeRecordById(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        IncomeRecord result = incomeRecordService.getIncomeRecordById(id, user);
        return ResponseEntity.ok(IncomeRecordMapper.toDto(result));
    }

    @Operation(summary = "List the current user's income records",
            description = "Returns every record of the logged-in user. No filtering, paging or ordering yet.")
    @ApiResponse(responseCode = "200", description = "The records (empty list if none)")
    @GetMapping
    public ResponseEntity<List<IncomeRecordResponseDto>> getIncomeRecordsByUser(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {
        User user = getUser(oidcUser);
        List<IncomeRecordResponseDto> result = incomeRecordService.getIncomeRecordsByUser(user)
                .stream()
                .map(IncomeRecordMapper::toDto)
                .toList();
        return ResponseEntity.ok(result);
    }

    private User getUser(OidcUser oidcUser) {
        return userService.findByGoogleId(oidcUser.getSubject());
    }
}