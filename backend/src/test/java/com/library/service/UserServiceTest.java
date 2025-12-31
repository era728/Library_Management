package com.library.service;

import com.library.entity.User;
import com.library.repository.UserRepository;
import com.library.util.JwtUtil;
import com.library.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordUtil passwordUtil;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser_Success() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("test@example.com");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("testuser");
        savedUser.setPassword("encryptedPassword");
        savedUser.setEmail("test@example.com");
        savedUser.setRole(User.Role.USER);

        // 模拟依赖
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordUtil.encryptPassword("password123")).thenReturn("encryptedPassword");
        when(userRepository.save(user)).thenReturn(savedUser);

        // 执行测试
        User result = userService.registerUser(user);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("encryptedPassword", result.getPassword());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(User.Role.USER, result.getRole());

        // 验证调用
        verify(userRepository, times(1)).existsByUsername("testuser");
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(passwordUtil, times(1)).encryptPassword("password123");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testRegisterUser_UsernameExists() {
        // 准备测试数据
        User user = new User();
        user.setUsername("existinguser");
        user.setPassword("password123");
        user.setEmail("test@example.com");

        // 模拟依赖
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        // 执行测试并验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerUser(user);
        });

        assertEquals("Username already exists", exception.getMessage());

        // 验证调用
        verify(userRepository, times(1)).existsByUsername("existinguser");
        verify(userRepository, never()).existsByEmail(anyString());
        verify(passwordUtil, never()).encryptPassword(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_EmailExists() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("existing@example.com");

        // 模拟依赖
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // 执行测试并验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerUser(user);
        });

        assertEquals("Email already exists", exception.getMessage());

        // 验证调用
        verify(userRepository, times(1)).existsByUsername("testuser");
        verify(userRepository, times(1)).existsByEmail("existing@example.com");
        verify(passwordUtil, never()).encryptPassword(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        // 准备测试数据
        String username = "testuser";
        String password = "password123";
        String encryptedPassword = "encryptedPassword";
        String token = "jwt-token";

        User user = new User();
        user.setUsername(username);
        user.setPassword(encryptedPassword);
        user.setRole(User.Role.USER);

        // 模拟依赖
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordUtil.checkPassword(password, encryptedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(username, "USER")).thenReturn(token);

        // 执行测试
        String result = userService.login(username, password);

        // 验证结果
        assertEquals(token, result);

        // 验证调用
        verify(userRepository, times(1)).findByUsername(username);
        verify(passwordUtil, times(1)).checkPassword(password, encryptedPassword);
        verify(jwtUtil, times(1)).generateToken(username, "USER");
    }

    @Test
    void testLogin_UserNotFound() {
        // 准备测试数据
        String username = "nonexistentuser";
        String password = "password123";

        // 模拟依赖
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // 执行测试并验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(username, password);
        });

        assertEquals("Invalid username or password", exception.getMessage());

        // 验证调用
        verify(userRepository, times(1)).findByUsername(username);
        verify(passwordUtil, never()).checkPassword(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void testLogin_WrongPassword() {
        // 准备测试数据
        String username = "testuser";
        String password = "wrongpassword";
        String encryptedPassword = "encryptedPassword";

        User user = new User();
        user.setUsername(username);
        user.setPassword(encryptedPassword);
        user.setRole(User.Role.USER);

        // 模拟依赖
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordUtil.checkPassword(password, encryptedPassword)).thenReturn(false);

        // 执行测试并验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(username, password);
        });

        assertEquals("Invalid username or password", exception.getMessage());

        // 验证调用
        verify(userRepository, times(1)).findByUsername(username);
        verify(passwordUtil, times(1)).checkPassword(password, encryptedPassword);
        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void testGetAllUsers() {
        // 准备测试数据
        List<User> users = new ArrayList<>();
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("user1");
        users.add(user1);

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        users.add(user2);

        // 模拟依赖
        when(userRepository.findAll()).thenReturn(users);

        // 执行测试
        List<User> result = userService.getAllUsers();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());

        // 验证调用
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetUserById_Success() {
        // 准备测试数据
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");

        // 模拟依赖
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // 执行测试
        Optional<User> result = userService.getUserById(userId);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals(userId, result.get().getId());
        assertEquals("testuser", result.get().getUsername());

        // 验证调用
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void testGetUserById_NotFound() {
        // 准备测试数据
        Long userId = 999L;

        // 模拟依赖
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // 执行测试
        Optional<User> result = userService.getUserById(userId);

        // 验证结果
        assertFalse(result.isPresent());

        // 验证调用
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void testGetUserByUsername_Success() {
        // 准备测试数据
        String username = "testuser";
        User user = new User();
        user.setId(1L);
        user.setUsername(username);

        // 模拟依赖
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // 执行测试
        Optional<User> result = userService.getUserByUsername(username);

        // 验证结果
        assertTrue(result.isPresent());
        assertEquals(username, result.get().getUsername());

        // 验证调用
        verify(userRepository, times(1)).findByUsername(username);
    }

    @Test
    void testGetUserByUsername_NotFound() {
        // 准备测试数据
        String username = "nonexistentuser";

        // 模拟依赖
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // 执行测试
        Optional<User> result = userService.getUserByUsername(username);

        // 验证结果
        assertFalse(result.isPresent());

        // 验证调用
        verify(userRepository, times(1)).findByUsername(username);
    }

    @Test
    void testUpdateUser() {
        // 准备测试数据
        User user = new User();
        user.setId(1L);
        user.setUsername("updateduser");
        user.setEmail("updated@example.com");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("updateduser");
        updatedUser.setEmail("updated@example.com");

        // 模拟依赖
        when(userRepository.save(user)).thenReturn(updatedUser);

        // 执行测试
        User result = userService.updateUser(user);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("updateduser", result.getUsername());
        assertEquals("updated@example.com", result.getEmail());

        // 验证调用
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testDeleteUser() {
        // 准备测试数据
        Long userId = 1L;

        // 执行测试
        userService.deleteUser(userId);

        // 验证调用
        verify(userRepository, times(1)).deleteById(userId);
    }
}
