package com.example.userservice.service;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.entity.User;
import com.example.userservice.exception.ResourceNotFoundException;
import com.example.userservice.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ============================================================
 * UNIT TEST FOR SERVICE LAYER
 * ============================================================
 *
 * PURPOSE:
 *  - Verify business logic in isolation.
 *  - Ensure service behaves correctly independent of database.
 *
 * CRITICAL PRINCIPLE:
 *  - This is a PURE UNIT TEST.
 *  - We DO NOT load Spring context.
 *  - We DO NOT connect to database.
 *
 * WHY?
 *  - Unit tests must be FAST.
 *  - Deterministic.
 *  - Focused only on business rules.
 *
 * ARCHITECTURE BEING TESTED:
 *
 *    Controller → Service → Repository
 *
 * In this test:
 *    We isolate the Service.
 *    Repository is mocked.
 *
 * ============================================================
 */
class UserServiceTest {

    /**
     * @Mock
     *
     * Creates a MOCK object of UserRepository.
     *
     * Important:
     *  - This is NOT a real repository.
     *  - It does NOT connect to database.
     *  - It is a proxy created by Mockito.
     *
     * Mockito internally:
     *  - Uses ByteBuddy to create a subclass proxy.
     *  - Intercepts method calls.
     *  - Returns predefined behavior (stubbing).
     */
    @Mock
    private UserRepository userRepository;

    /**
     * @InjectMocks
     *
     * Creates real instance of UserServiceImpl
     * and injects mocked dependencies into it.
     *
     * Equivalent to:
     *
     *   userService = new UserServiceImpl(userRepository);
     *
     * But Mockito does it automatically.
     *
     * Very important interview point:
     *  - @InjectMocks does constructor injection.
     *  - If multiple constructors exist, Mockito picks the largest one.
     */
    @InjectMocks
    private com.example.userservice.service.UserServiceImpl userService;

    /**
     * MockitoAnnotations.openMocks(this)
     *
     * Initializes all @Mock and @InjectMocks annotations.
     *
     * Without this:
     *  - Mocks remain null.
     *
     * Alternative modern approach:
     *  @ExtendWith(MockitoExtension.class)
     *
     * Which removes need for manual initialization.
     */
    public UserServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * ============================================================
     * TEST CASE 1: Successful User Creation
     * ============================================================
     *
     * Scenario:
     *  - Email does NOT already exist.
     *  - Repository.save() returns saved entity.
     *
     * We test:
     *  - Correct response returned.
     *  - Repository.save() invoked exactly once.
     */
    @Test
    void createUser_success() {

        // ========================================================
        // ARRANGE PHASE
        // ========================================================
        // Arrange = Prepare inputs and mock behavior.

        UserRequest request = new UserRequest();
        request.setName("John");
        request.setEmail("john@test.com");

        /**
         * STUBBING
         *
         * when(...).thenReturn(...)
         *
         * This means:
         *  - When userRepository.existsByEmail("john@test.com")
         *  - Then return false.
         *
         * Without this:
         *  - Default return for boolean would be false.
         *
         * But explicit stubbing improves clarity.
         */
        when(userRepository.existsByEmail("john@test.com"))
                .thenReturn(false);

        /**
         * Prepare fake saved entity.
         * This simulates database returning persisted entity.
         */
        User savedUser = new User();
        savedUser.setName("John");
        savedUser.setEmail("john@test.com");

        /**
         * any(User.class)
         *
         * Matcher that accepts any User instance.
         *
         * Important:
         *  - Mockito uses argument matchers.
         *  - If you use matchers, all arguments must use matchers.
         */
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        // ========================================================
        // ACT PHASE
        // ========================================================
        // Act = Execute the method under test.

        var response = userService.createUser(request);

        // ========================================================
        // ASSERT PHASE
        // ========================================================
        // Assert = Verify expected behavior.

        /**
         * assertEquals(expected, actual)
         *
         * Verifies business result.
         */
        assertEquals("John", response.getName());

        /**
         * verify(...)
         *
         * Verifies interaction.
         *
         * times(1):
         *  - Ensures repository.save() was called exactly once.
         *
         * If save() was never called → test fails.
         * If save() called twice → test fails.
         *
         * This verifies BUSINESS FLOW.
         */
        verify(userRepository, times(1))
                .save(any(User.class));
    }

    /**
     * ============================================================
     * TEST CASE 2: User Not Found Scenario
     * ============================================================
     *
     * Scenario:
     *  - Repository returns Optional.empty()
     *  - Service should throw ResourceNotFoundException
     */
    @Test
    void getUserById_notFound() {

        /**
         * Stub repository to simulate:
         *  - No user found in database.
         */
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        /**
         * assertThrows
         *
         * Verifies exception is thrown.
         *
         * Syntax:
         *   assertThrows(ExpectedException.class, executable)
         *
         * Lambda expression:
         *   () -> userService.getUserById(1L)
         *
         * This delays execution until assertion runs.
         */
        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(1L));
    }
}