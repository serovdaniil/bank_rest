package com.example.bankcards.controller;

import com.example.bankcards.dto.UserAccountSearchRequestDto;
import com.example.bankcards.dto.UserCreateEditableDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.service.UserAccountService;
import com.example.bankcards.service.criteria.UserAccountCriteria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing user accounts.
 * Provides endpoints for CRUD operations, activation, and blocking of users.
 * <p>
 * Handles requests under the "/users" path.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "UserAccount", description = "API for CRUD user account")
public class UserAccountController {

    private final UserAccountService userAccountService;

    /**
     * Retrieves a paginated list of user accounts based on search criteria.
     *
     * @param request DTO containing pagination and search filters
     * @return paginated list of user accounts
     */
    @Operation(summary = "Get paginated list of users")
    @GetMapping("/")
    public ResponseEntity<Page<UserDto>> getUsers(UserAccountSearchRequestDto request) {
        UserAccountCriteria criteria = new UserAccountCriteria();
        criteria.setLastName(request.getLastName());
        criteria.setRole(request.getRole());

        Page<UserDto> users = userAccountService.findAll(criteria, PageRequest.of(request.getPage(), request.getSize()))
                .map(UserDto::fromEntity);

        return ResponseEntity.ok(users);
    }

    /**
     * Creates a new user account.
     *
     * @param request DTO containing user account information
     * @return HTTP response indicating the result of the operation
     */
    @Operation(summary = "Create a new user")
    @PostMapping("/")
    public ResponseEntity<Void> createUser(@Valid @RequestBody UserCreateEditableDto request) {
        UserAccount userAccount = new UserAccount();
        request.update(userAccount);
        userAccountService.save(userAccount);

        return ResponseEntity.ok().build();
    }

    /**
     * Updates an existing user account.
     *
     * @param userId  ID of the user to update
     * @param request DTO containing updated user information
     * @return HTTP response indicating the result of the operation
     */
    @Operation(summary = "Update an existing user")
    @PutMapping("/{userId}")
    public ResponseEntity<Void> updateUser(@PathVariable String userId, @Valid @RequestBody UserCreateEditableDto request) {
        UserAccount userAccount = userAccountService.getById(userId);
        request.update(userAccount);
        userAccountService.save(userAccount);

        return ResponseEntity.ok().build();
    }

    /**
     * Deletes a user account.
     *
     * @param userId ID of the user to delete
     * @return HTTP response indicating the result of the operation
     */
    @Operation(summary = "Delete a user")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        userAccountService.delete(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Blocks a user account.
     *
     * @param userId ID of the user to block
     * @return HTTP response indicating the result of the operation
     */
    @Operation(summary = "Block a user")
    @PutMapping("/{userId}/block")
    public ResponseEntity<UserDto> blockUser(@PathVariable String userId) {
        userAccountService.blockUser(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Activates a user account.
     *
     * @param userId ID of the user to activate
     * @return HTTP response indicating the result of the operation
     */
    @Operation(summary = "Activate a user")
    @PutMapping("/{userId}/activate")
    public ResponseEntity<UserDto> activateUser(@PathVariable String userId) {
        userAccountService.activateUser(userId);
        return ResponseEntity.ok().build();
    }

}
