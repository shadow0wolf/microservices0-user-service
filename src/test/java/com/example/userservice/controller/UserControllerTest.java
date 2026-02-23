package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.exception.ResourceNotFoundException;
import com.example.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ============================================================
 * WebMvc Slice Test for UserController
 * ============================================================
 *
 * Loads:
 *  - Only web layer
 *  - Controller
 *  - Validation
 *  - Jackson
 *
 * Service is mocked.
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    // =========================================================
    // CREATE
    // =========================================================

    @Test
    void createUser_success() throws Exception {

        UserRequest request = new UserRequest();
        request.setEmail("email1@email.com");
        request.setName("user1");

        UserResponse response =
                new UserResponse(1L, "user1", "email1@email.com");

        when(userService.createUser(any(UserRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("user1"));
    }

    @Test
    void createUser_validationFail() throws Exception {

        UserRequest request = new UserRequest();
        request.setEmail(""); // invalid
        request.setName("");  // invalid

        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    // =========================================================
    // UPDATE
    // =========================================================

    @Test
    void updateUser_success() throws Exception {

        UserRequest request = new UserRequest();
        request.setEmail("updated@email.com");
        request.setName("updated");

        UserResponse response =
                new UserResponse(1L, "updated", "updated@email.com");

        when(userService.updateUser(eq(1L), any(UserRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        put("/api/users/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@email.com"));
    }

    @Test
    void updateUser_notFound() throws Exception {

        when(userService.updateUser(eq(1L), any(UserRequest.class)))
                .thenThrow(new ResourceNotFoundException("User not found"));

        UserRequest request = new UserRequest();
        request.setEmail("updated@email.com");
        request.setName("updated");

        mockMvc.perform(
                        put("/api/users/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isNotFound());
    }

    // =========================================================
    // DELETE
    // =========================================================

    @Test
    void deleteUser_success() throws Exception {

        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void deleteUser_notFound() throws Exception {

        doThrow(new ResourceNotFoundException("User not found"))
                .when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNotFound());
    }

    // =========================================================
    // FIND BY ID
    // =========================================================

    @Test
    void findUser_success() throws Exception {

        UserResponse response =
                new UserResponse(1L, "name1", "email1@aaa.com");

        when(userService.getUserById(anyLong()))
                .thenReturn(response);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("name1"));
    }

    @Test
    void findUser_notFound() throws Exception {

        when(userService.getUserById(anyLong()))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isNotFound());
    }

    // =========================================================
    // FIND ALL
    // =========================================================

    @Test
    void findAll_success() throws Exception {

        when(userService.getAllUsers())
                .thenReturn(java.util.List.of(
                        new UserResponse(1L, "user1", "email1@email.com")
                ));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void findAll_emptyList() throws Exception {

        when(userService.getAllUsers())
                .thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}