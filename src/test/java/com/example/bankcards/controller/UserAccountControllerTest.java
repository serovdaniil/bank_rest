package com.example.bankcards.controller;

import com.example.bankcards.dto.UserAccountSearchRequestDto;
import com.example.bankcards.dto.UserCreateEditableDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountControllerTest {

    @Mock
    private UserAccountService userAccountService;

    @InjectMocks
    private UserAccountController controller;

    private UserAccountSearchRequestDto searchRequest;

    @BeforeEach
    void setUp() {
        searchRequest = new UserAccountSearchRequestDto();
        searchRequest.setPage(0);
        searchRequest.setSize(10);
        searchRequest.setLastName("Doe");
        searchRequest.setRole(UserRole.CUSTOMER);
    }

    /**
     * Test for retrieving a paginated list of users.
     */
    @Test
    void getUsers() {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID().toString());
        user.setFirstName("John");
        user.setLastName("Doe");

        Page<UserAccount> userPage = new PageImpl<>(List.of(user));
        when(userAccountService.findAll(any(), any(PageRequest.class))).thenReturn(userPage);

        ResponseEntity<Page<UserDto>> response = controller.getUsers(searchRequest);

        assertNotNull(response);
        assertEquals(1, response.getBody().getTotalElements());
        verify(userAccountService).findAll(any(), any(PageRequest.class));
    }

    /**
     * Test for creating a new user account.
     */
    @Test
    void createUser() {
        UserCreateEditableDto dto = new UserCreateEditableDto();
        dto.setUsername("johndoe");

        ResponseEntity<Void> response = controller.createUser(dto);

        assertEquals(200, response.getStatusCodeValue());
        verify(userAccountService).save(any(UserAccount.class));
    }

    /**
     * Test for updating an existing user account.
     */
    @Test
    void updateUser() {
        UserCreateEditableDto dto = new UserCreateEditableDto();
        dto.setUsername("johndoe");

        String id = UUID.randomUUID().toString();
        UserAccount existingUser = new UserAccount();
        existingUser.setId(id);

        when(userAccountService.getById(id)).thenReturn(existingUser);

        ResponseEntity<Void> response = controller.updateUser(id, dto);

        assertEquals(200, response.getStatusCodeValue());
        verify(userAccountService).save(existingUser);
    }

    /**
     * Test for deleting a user account.
     */
    @Test
    void deleteUser() {
        String id = UUID.randomUUID().toString();
        ResponseEntity<Void> response = controller.deleteUser(id);

        assertEquals(200, response.getStatusCodeValue());
        verify(userAccountService).delete(id);
    }

    /**
     * Test for blocking a user account.
     */
    @Test
    void blockUser() {
        String id = UUID.randomUUID().toString();
        ResponseEntity<UserDto> response = controller.blockUser(id);

        assertEquals(200, response.getStatusCodeValue());
        verify(userAccountService).blockUser(id);
    }

    /**
     * Test for activating a user account.
     */
    @Test
    void activateUser() {
        String id = UUID.randomUUID().toString();
        ResponseEntity<UserDto> response = controller.activateUser(id);

        assertEquals(200, response.getStatusCodeValue());
        verify(userAccountService).activateUser(id);
    }
}
