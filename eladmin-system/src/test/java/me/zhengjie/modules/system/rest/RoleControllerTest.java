package me.zhengjie.modules.system.rest;

import me.zhengjie.modules.system.domain.Role;
import me.zhengjie.modules.system.service.RoleService;
import me.zhengjie.modules.system.service.dto.RoleDto;
import me.zhengjie.modules.system.service.dto.RoleQueryCriteria;
import me.zhengjie.modules.system.service.dto.RoleSmallDto;
import me.zhengjie.utils.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import com.alibaba.fastjson2.JSON;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoleService roleService;

    private Role testRole;
    private RoleDto testRoleDto;

    @BeforeEach
    void setUp() {
        testRole = new Role();
        testRole.setId(1L);
        testRole.setName("测试角色");
        testRole.setLevel(3);
        testRole.setDescription("测试用角色");

        testRoleDto = new RoleDto();
        testRoleDto.setId(1L);
        testRoleDto.setName("测试角色");
        testRoleDto.setLevel(3);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:list"})
    void testQueryRole() throws Exception {
        PageResult<RoleDto> pageResult = new PageResult<>();
        pageResult.setContent(Arrays.asList(testRoleDto));
        pageResult.setTotalElements(1);

        when(roleService.queryAll(any(RoleQueryCriteria.class), any(Pageable.class)))
                .thenReturn(pageResult);

        mockMvc.perform(get("/api/roles")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("测试角色"));

        verify(roleService).queryAll(any(RoleQueryCriteria.class), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:list"})
    void testGetAllRoles() throws Exception {
        List<RoleSmallDto> roles = Arrays.asList(new RoleSmallDto());
        when(roleService.queryAll()).thenReturn(roles);

        mockMvc.perform(get("/api/roles/all"))
                .andExpect(status().isOk());

        verify(roleService).queryAll();
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:add"})
    void testCreateRole() throws Exception {
        when(roleService.create(any(Role.class))).thenReturn(testRole);

        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testRole)))
                .andExpect(status().isCreated());

        verify(roleService).create(any(Role.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:edit"})
    void testUpdateRole() throws Exception {
        doNothing().when(roleService).update(any(Role.class));

        mockMvc.perform(put("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testRole)))
                .andExpect(status().isNoContent());

        verify(roleService).update(any(Role.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:del"})
    void testDeleteRole() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(2L));
        doNothing().when(roleService).delete(anySet());

        mockMvc.perform(delete("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(roleService).delete(anySet());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:list"})
    void testGetRoleLevel() throws Exception {
        when(roleService.findByUsersId(anyLong())).thenReturn(Arrays.asList(new RoleSmallDto()));

        mockMvc.perform(get("/api/roles/level"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:edit"})
    void testUpdateRoleMenu() throws Exception {
        doNothing().when(roleService).updateMenu(any(Role.class));

        mockMvc.perform(put("/api/roles/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testRole)))
                .andExpect(status().isNoContent());

        verify(roleService).updateMenu(any(Role.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"roles:list"})
    void testGetRoleById() throws Exception {
        when(roleService.findById(1L)).thenReturn(testRole);

        mockMvc.perform(get("/api/roles/1"))
                .andExpect(status().isOk());

        verify(roleService).findById(1L);
    }
}
