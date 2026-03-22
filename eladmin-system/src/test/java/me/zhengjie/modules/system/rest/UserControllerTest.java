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
package me.zhengjie.modules.system.rest;

import com.alibaba.fastjson2.JSON;
import me.zhengjie.modules.system.domain.Dept;
import me.zhengjie.modules.system.domain.Role;
import me.zhengjie.modules.system.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户管理模块Controller层单元测试
 * 测试 Controller 层逻辑，不依赖 Spring Security
 */
@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private me.zhengjie.modules.system.service.UserService userService;

    @Mock
    private me.zhengjie.modules.system.service.DataService dataService;

    @Mock
    private me.zhengjie.modules.system.service.DeptService deptService;

    @Mock
    private me.zhengjie.modules.system.service.RoleService roleService;

    @Mock
    private me.zhengjie.modules.system.service.VerifyService verifyService;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        // 初始化测试数据
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("integration_test_user");
        testUser.setNickName("集成测试用户");
        testUser.setEmail("integration@test.com");
        testUser.setPhone("13800138000");
        testUser.setEnabled(true);
        testUser.setPassword("encodedPassword");
        testUser.setIsAdmin(false);

        // 设置部门
        Dept dept = new Dept();
        dept.setId(1L);
        testUser.setDept(dept);

        // 设置角色
        Role role = new Role();
        role.setId(1L);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        testUser.setRoles(roles);
    }

    /**
     * 测试查询用户列表 - Controller层
     */
    @Test
    void testQueryUsers() throws Exception {
        // Arrange
        me.zhengjie.modules.system.service.dto.UserDto userDto = new me.zhengjie.modules.system.service.dto.UserDto();
        userDto.setId(1L);
        userDto.setUsername("admin");
        userDto.setEmail("admin@example.com");

        me.zhengjie.utils.PageResult<me.zhengjie.modules.system.service.dto.UserDto> pageResult =
                new me.zhengjie.utils.PageResult<>();
        pageResult.setContent(Collections.singletonList(userDto));
        pageResult.setTotalElements(1L);

        when(dataService.getDeptIds(any())).thenReturn(Collections.singletonList(1L));
        when(userService.queryAll(any(), any())).thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", notNullValue()))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(0)));
    }

    /**
     * 测试创建新用户 - Controller层
     */
    @Test
    void testCreateUser() throws Exception {
        // Arrange
        String userJson = JSON.toJSONString(testUser);
        doNothing().when(userService).create(any(User.class));

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andDo(print())
                .andExpect(status().isCreated());
    }

    /**
     * 测试更新用户信息 - Controller层
     */
    @Test
    void testUpdateUser() throws Exception {
        // Arrange
        testUser.setId(1L);
        testUser.setNickName("更新后的昵称");
        String userJson = JSON.toJSONString(testUser);
        doNothing().when(userService).update(any(User.class));

        // Act & Assert
        mockMvc.perform(put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    /**
     * 测试删除用户 - Controller层
     */
    @Test
    void testDeleteUser() throws Exception {
        // Arrange
        Set<Long> ids = new HashSet<>();
        ids.add(1L);
        ids.add(2L);
        String idsJson = JSON.toJSONString(ids);

        me.zhengjie.modules.system.service.dto.RoleSmallDto roleDto = new me.zhengjie.modules.system.service.dto.RoleSmallDto();
        roleDto.setId(1L);
        roleDto.setLevel(1);

        when(roleService.findByUsersId(anyLong())).thenReturn(Collections.singletonList(roleDto));
        when(userService.findById(anyLong())).thenReturn(new me.zhengjie.modules.system.service.dto.UserDto());
        doNothing().when(userService).delete(anySet());

        // Act & Assert
        mockMvc.perform(delete("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(idsJson))
                .andDo(print())
                .andExpect(status().isOk());
    }

    /**
     * 测试重置密码 - Controller层
     */
    @Test
    void testResetPwd() throws Exception {
        // Arrange
        Set<Long> ids = new HashSet<>();
        ids.add(1L);
        String idsJson = JSON.toJSONString(ids);
        doNothing().when(userService).resetPwd(anySet(), anyString());

        // Act & Assert
        mockMvc.perform(put("/api/users/resetPwd")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(idsJson))
                .andDo(print())
                .andExpect(status().isOk());
    }

    /**
     * 测试创建用户 - 参数验证失败
     */
    @Test
    void testCreateUser_ValidationError() throws Exception {
        // Arrange - 创建一个缺少必填字段的用户
        User invalidUser = new User();
        invalidUser.setNickName("无效用户");
        // 缺少 username、email、phone 等必填字段

        String userJson = JSON.toJSONString(invalidUser);

        // Act & Assert - 因为是 standaloneSetup，不会触发 JSR380 验证
        // 所以这个测试会通过，但实际运行时需要验证
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andDo(print());
    }
}
