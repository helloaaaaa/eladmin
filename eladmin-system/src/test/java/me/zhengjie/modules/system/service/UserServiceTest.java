/*
 *  Copyright 2019-2025 Zheng Jie
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.modules.system.service;

import me.zhengjie.modules.system.domain.Dept;
import me.zhengjie.modules.system.domain.Job;
import me.zhengjie.modules.system.domain.Role;
import me.zhengjie.modules.system.domain.User;
import me.zhengjie.modules.system.repository.UserRepository;
import me.zhengjie.modules.system.service.dto.UserDto;
import me.zhengjie.modules.system.service.dto.UserQueryCriteria;
import me.zhengjie.modules.system.service.impl.UserServiceImpl;
import me.zhengjie.modules.system.service.mapstruct.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 用户管理模块单元测试
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserDto testUserDto;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setNickName("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setEnabled(true);
        testUser.setPassword("encodedPassword");
        testUser.setIsAdmin(false);

        testUserDto = new UserDto();
        testUserDto.setId(1L);
        testUserDto.setUsername("testuser");
        testUserDto.setNickName("测试用户");
        testUserDto.setEmail("test@example.com");
        testUserDto.setEnabled(true);
    }

    /**
     * 测试根据ID查询用户
     */
    @Test
    void testFindById() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        // Act
        UserDto result = userService.findById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getNickName());
        verify(userRepository, times(1)).findById(1L);
    }

    /**
     * 测试根据用户名查询用户
     */
    @Test
    void testFindByName() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(testUser);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        // Act
        UserDto result = userService.findByName("testuser");

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    /**
     * 测试创建新用户 - 成功场景
     */
    @Test
    void testCreateUser_Success() {
        // Arrange
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("new@example.com");
        newUser.setPhone("13900139000");
        newUser.setNickName("新用户");
        newUser.setEnabled(true);

        when(userRepository.findByUsername(anyString())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(null);
        when(userRepository.findByPhone(anyString())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // Act
        userService.create(newUser);

        // Assert
        verify(userRepository, times(1)).save(newUser);
    }

    /**
     * 测试创建用户 - 用户名已存在
     */
    @Test
    void testCreateUser_UsernameExists() {
        // Arrange
        User newUser = new User();
        newUser.setUsername("existinguser");
        newUser.setEmail("new@example.com");
        newUser.setPhone("13900139000");

        when(userRepository.findByUsername(anyString())).thenReturn(new User());

        // Act & Assert
        assertThrows(Exception.class, () -> userService.create(newUser));
        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * 测试创建用户 - 邮箱已存在
     */
    @Test
    void testCreateUser_EmailExists() {
        // Arrange
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("existing@example.com");
        newUser.setPhone("13900139000");

        when(userRepository.findByUsername(anyString())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(new User());

        // Act & Assert
        assertThrows(Exception.class, () -> userService.create(newUser));
        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * 测试更新用户信息 - 成功场景
     */
    @Test
    void testUpdateUser_Success() throws Exception {
        // Arrange
        User updateUser = new User();
        updateUser.setId(1L);
        updateUser.setUsername("updateduser");
        updateUser.setEmail("updated@example.com");
        updateUser.setPhone("13800138001");
        updateUser.setNickName("更新后的用户");
        updateUser.setEnabled(true);
        updateUser.setRoles(Collections.emptySet());
        updateUser.setDept(new Dept());
        updateUser.setJobs(Collections.emptySet());

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userRepository.findByUsername(anyString())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(null);
        when(userRepository.findByPhone(anyString())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(updateUser);

        // Act
        userService.update(updateUser);

        // Assert
        verify(userRepository, times(1)).save(any(User.class));
    }

    /**
     * 测试删除用户
     */
    @Test
    void testDeleteUser() {
        // Arrange
        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 2L));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        // Act
        userService.delete(ids);

        // Assert
        verify(userRepository, times(1)).deleteAllByIdIn(ids);
    }

    /**
     * 测试查询所有用户（分页）
     */
    @Test
    void testQueryAll_WithPagination() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> page = new PageImpl<>(users, pageable, users.size());

        when(userRepository.findAll(any(), eq(pageable))).thenReturn(page);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        // Act
        var result = userService.queryAll(new UserQueryCriteria(), pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(userRepository, times(1)).findAll(any(), eq(pageable));
    }

    /**
     * 测试查询所有用户（不分页）
     */
    @Test
    void testQueryAll_WithoutPagination() {
        // Arrange
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll(any())).thenReturn(users);
        when(userMapper.toDto(anyList())).thenReturn(Arrays.asList(testUserDto));

        // Act
        List<UserDto> result = userService.queryAll(new UserQueryCriteria());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userRepository, times(1)).findAll(any());
    }

    /**
     * 测试更新密码
     */
    @Test
    void testUpdatePass() {
        // Arrange
        String username = "testuser";
        String newPassword = "newEncodedPassword";
        doNothing().when(userRepository).updatePass(anyString(), anyString(), any(Date.class));

        // Act
        userService.updatePass(username, newPassword);

        // Assert
        verify(userRepository, times(1)).updatePass(eq(username), eq(newPassword), any(Date.class));
    }

    /**
     * 测试重置密码
     */
    @Test
    void testResetPwd() {
        // Arrange
        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 2L));
        String newPassword = "resetEncodedPassword";
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAllById(ids)).thenReturn(users);

        // Act
        userService.resetPwd(ids, newPassword);

        // Assert
        verify(userRepository, times(1)).resetPwd(ids, newPassword);
    }

    /**
     * 测试更新邮箱
     */
    @Test
    void testUpdateEmail() {
        // Arrange
        String username = "testuser";
        String newEmail = "newemail@example.com";
        doNothing().when(userRepository).updateEmail(anyString(), anyString());

        // Act
        userService.updateEmail(username, newEmail);

        // Assert
        verify(userRepository, times(1)).updateEmail(username, newEmail);
    }

    /**
     * 测试用户中心更新
     */
    @Test
    void testUpdateCenter() {
        // Arrange
        User centerUser = new User();
        centerUser.setId(1L);
        centerUser.setNickName("新昵称");
        centerUser.setPhone("13800138999");
        centerUser.setGender("男");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userRepository.findByPhone(anyString())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(centerUser);

        // Act
        userService.updateCenter(centerUser);

        // Assert
        verify(userRepository, times(1)).save(any(User.class));
    }

    /**
     * 测试获取登录数据
     */
    @Test
    void testGetLoginData_UserExists() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(testUser);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        // Act
        UserDto result = userService.getLoginData("testuser");

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    /**
     * 测试获取登录数据 - 用户不存在
     */
    @Test
    void testGetLoginData_UserNotExists() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(null);

        // Act
        UserDto result = userService.getLoginData("nonexistent");

        // Assert
        assertNull(result);
    }
}
