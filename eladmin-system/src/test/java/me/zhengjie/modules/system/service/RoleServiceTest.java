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

import me.zhengjie.modules.system.domain.Menu;
import me.zhengjie.modules.system.domain.Role;
import me.zhengjie.modules.system.domain.User;
import me.zhengjie.modules.system.repository.RoleRepository;
import me.zhengjie.modules.system.repository.UserRepository;
import me.zhengjie.modules.system.service.dto.RoleDto;
import me.zhengjie.modules.system.service.dto.RoleQueryCriteria;
import me.zhengjie.modules.system.service.dto.RoleSmallDto;
import me.zhengjie.modules.system.service.dto.UserDto;
import me.zhengjie.modules.system.service.impl.RoleServiceImpl;
import me.zhengjie.modules.system.service.mapstruct.RoleMapper;
import me.zhengjie.modules.system.service.mapstruct.RoleSmallMapper;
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
import org.springframework.data.domain.Sort;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 角色管理模块单元测试
 */
@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private RoleSmallMapper roleSmallMapper;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role testRole;
    private RoleDto testRoleDto;
    private RoleSmallDto testRoleSmallDto;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testRole = new Role();
        testRole.setId(1L);
        testRole.setName("ADMIN");
        testRole.setLevel(1);
        testRole.setDescription("管理员角色");
        testRole.setDataScope("全部");
//        testRole.setEnabled(true);

        testRoleDto = new RoleDto();
        testRoleDto.setId(1L);
        testRoleDto.setName("ADMIN");
        testRoleDto.setLevel(1);
        testRoleDto.setDescription("管理员角色");

        testRoleSmallDto = new RoleSmallDto();
        testRoleSmallDto.setId(1L);
        testRoleSmallDto.setName("ADMIN");
        testRoleSmallDto.setLevel(1);
    }

    /**
     * 测试根据ID查询角色
     */
    @Test
    void testFindById() {
        // Arrange
        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(testRole));
        when(roleMapper.toDto(any(Role.class))).thenReturn(testRoleDto);

        // Act
        RoleDto result = roleService.findById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("ADMIN", result.getName());
        assertEquals(1, result.getLevel());
        verify(roleRepository, times(1)).findById(1L);
    }

    /**
     * 测试查询所有角色（不分页）
     */
    @Test
    void testQueryAll_WithoutPagination() {
        // Arrange
        List<Role> roles = Arrays.asList(testRole);
        Sort sort = Sort.by(Sort.Direction.ASC, "level");
        when(roleRepository.findAll(sort)).thenReturn(roles);
        when(roleMapper.toDto(anyList())).thenReturn(Arrays.asList(testRoleDto));

        // Act
        List<RoleDto> result = roleService.queryAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ADMIN", result.get(0).getName());
        verify(roleRepository, times(1)).findAll(sort);
    }

    /**
     * 测试查询所有角色（带条件）
     */
    @Test
    void testQueryAll_WithCriteria() {
        // Arrange
        List<Role> roles = Arrays.asList(testRole);
        when(roleRepository.findAll(any())).thenReturn(roles);
        when(roleMapper.toDto(anyList())).thenReturn(Arrays.asList(testRoleDto));

        // Act
        List<RoleDto> result = roleService.queryAll(new RoleQueryCriteria());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(roleRepository, times(1)).findAll(any());
    }

    /**
     * 测试查询所有角色（分页）
     */
    @Test
    void testQueryAll_WithPagination() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Role> roles = Arrays.asList(testRole);
        Page<Role> page = new PageImpl<>(roles, pageable, roles.size());

        when(roleRepository.findAll(any(), eq(pageable))).thenReturn(page);
        when(roleMapper.toDto(any(Role.class))).thenReturn(testRoleDto);

        // Act
        var result = roleService.queryAll(new RoleQueryCriteria(), pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(roleRepository, times(1)).findAll(any(), eq(pageable));
    }

    /**
     * 测试创建新角色 - 成功场景
     */
    @Test
    void testCreateRole_Success() {
        // Arrange
        Role newRole = new Role();
        newRole.setName("NEW_ROLE");
        newRole.setLevel(2);
        newRole.setDescription("新角色");

        when(roleRepository.findByName(anyString())).thenReturn(null);
        when(roleRepository.save(any(Role.class))).thenReturn(newRole);

        // Act
        roleService.create(newRole);

        // Assert
        verify(roleRepository, times(1)).save(newRole);
    }

    /**
     * 测试创建角色 - 角色名称已存在
     */
    @Test
    void testCreateRole_NameExists() {
        // Arrange
        Role newRole = new Role();
        newRole.setName("EXISTING_ROLE");
        newRole.setLevel(2);

        when(roleRepository.findByName(anyString())).thenReturn(new Role());

        // Act & Assert
        assertThrows(Exception.class, () -> roleService.create(newRole));
        verify(roleRepository, never()).save(any(Role.class));
    }

    /**
     * 测试更新角色信息 - 成功场景
     */
    @Test
    void testUpdateRole_Success() {
        // Arrange
        Role updateRole = new Role();
        updateRole.setId(1L);
        updateRole.setName("UPDATED_ROLE");
        updateRole.setLevel(2);
        updateRole.setDescription("更新后的角色");
        updateRole.setDataScope("自定义");

        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(testRole));
        when(roleRepository.findByName(anyString())).thenReturn(null);
        when(roleRepository.save(any(Role.class))).thenReturn(updateRole);

        // Act
        roleService.update(updateRole);

        // Assert
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    /**
     * 测试更新角色 - 角色名称已存在
     */
    @Test
    void testUpdateRole_NameExists() {
        // Arrange
        Role updateRole = new Role();
        updateRole.setId(1L);
        updateRole.setName("EXISTING_NAME");

        Role existingRole = new Role();
        existingRole.setId(2L);
        existingRole.setName("EXISTING_NAME");

        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(testRole));
        when(roleRepository.findByName(anyString())).thenReturn(existingRole);

        // Act & Assert
        assertThrows(Exception.class, () -> roleService.update(updateRole));
        verify(roleRepository, never()).save(any(Role.class));
    }

    /**
     * 测试更新角色菜单
     */
    @Test
    void testUpdateMenu() {
        // Arrange
        Role roleWithMenus = new Role();
        roleWithMenus.setId(1L);
        Set<Menu> menus = new HashSet<>();
        Menu menu1 = new Menu();
        menu1.setId(1L);
        menus.add(menu1);
        roleWithMenus.setMenus(menus);

        List<User> users = Arrays.asList(new User());

        when(roleMapper.toEntity(any(RoleDto.class))).thenReturn(testRole);
        when(userRepository.findByRoleId(anyLong())).thenReturn(users);
        when(roleRepository.save(any(Role.class))).thenReturn(testRole);

        // Act
        roleService.updateMenu(roleWithMenus, testRoleDto);

        // Assert
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    /**
     * 测试删除角色
     */
    @Test
    void testDeleteRole() {
        // Arrange
        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 2L));
        when(userRepository.countByRoles(anySet())).thenReturn(0L);

        // Act
        roleService.delete(ids);

        // Assert
        verify(roleRepository, times(1)).deleteAllByIdIn(ids);
    }

    /**
     * 测试删除角色 - 存在用户关联
     */
    @Test
    void testDeleteRole_WithUserAssociation() {
        // Arrange
        Set<Long> ids = new HashSet<>(Arrays.asList(1L));
        when(userRepository.countByRoles(anySet())).thenReturn(1L);

        // Act & Assert
        roleService.verification(ids);
    }

    /**
     * 测试根据用户ID查询角色
     */
    @Test
    void testFindByUsersId() {
        // Arrange
        Set<Role> roles = new HashSet<>(Arrays.asList(testRole));
        when(roleRepository.findByUserId(anyLong())).thenReturn(roles);
        when(roleSmallMapper.toDto(anyList())).thenReturn(Arrays.asList(testRoleSmallDto));

        // Act
        List<RoleSmallDto> result = roleService.findByUsersId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ADMIN", result.get(0).getName());
        verify(roleRepository, times(1)).findByUserId(1L);
    }

    /**
     * 测试根据角色集合查询最低级别
     */
    @Test
    void testFindByRoles() {
        // Arrange
        Set<Role> roles = new HashSet<>(Arrays.asList(testRole));
        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(testRole));
        when(roleMapper.toDto(any(Role.class))).thenReturn(testRoleDto);

        // Act
        Integer result = roleService.findByRoles(roles);

        // Assert
        assertNotNull(result);
        assertEquals(1, result);
    }

    /**
     * 测试根据角色集合查询级别 - 空角色集合
     */
    @Test
    void testFindByRoles_EmptyRoles() {
        // Arrange
        Set<Role> roles = Collections.emptySet();

        // Act
        Integer result = roleService.findByRoles(roles);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.MAX_VALUE, result);
    }

    /**
     * 测试构建用户权限 - 管理员用户
     */
    @Test
    void testBuildPermissions_AdminUser() {
        // Arrange
        UserDto adminUser = new UserDto();
        adminUser.setId(1L);
        adminUser.setIsAdmin(true);

        // Act
        var result = roleService.buildPermissions(adminUser);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("admin", result.get(0).getAuthority());
    }

    /**
     * 测试构建用户权限 - 普通用户
     */
    @Test
    void testBuildPermissions_NormalUser() {
        // Arrange
        UserDto normalUser = new UserDto();
        normalUser.setId(2L);
        normalUser.setIsAdmin(false);

        Set<Role> roles = new HashSet<>(Arrays.asList(testRole));
        Menu menu = new Menu();
        menu.setPermission("user:list");
        testRole.setMenus(new HashSet<>(Arrays.asList(menu)));

        when(roleRepository.findByUserId(anyLong())).thenReturn(roles);

        // Act
        var result = roleService.buildPermissions(normalUser);

        // Assert
        assertNotNull(result);
        verify(roleRepository, times(1)).findByUserId(2L);
    }

    /**
     * 测试验证角色是否有关联用户 - 无关联
     */
    @Test
    void testVerification_NoUserAssociation() {
        // Arrange
        Set<Long> ids = new HashSet<>(Arrays.asList(1L));
        when(userRepository.countByRoles(anySet())).thenReturn(0L);

        // Act & Assert - should not throw exception
        roleService.verification(ids);
    }

    /**
     * 测试根据菜单ID查询角色
     */
    @Test
    void testFindInMenuId() {
        // Arrange
        List<Long> menuIds = Arrays.asList(1L, 2L);
        List<Role> roles = Arrays.asList(testRole);
        when(roleRepository.findInMenuId(anyList())).thenReturn(roles);

        // Act
        List<Role> result = roleService.findInMenuId(menuIds);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(roleRepository, times(1)).findInMenuId(menuIds);
    }

    /**
     * 测试解除菜单关联
     */
    @Test
    void testUntiedMenu() {
        // Arrange
        Long menuId = 1L;
        doNothing().when(roleRepository).untiedMenu(anyLong());

        // Act
        roleService.untiedMenu(menuId);

        // Assert
        verify(roleRepository, times(1)).untiedMenu(menuId);
    }
}
