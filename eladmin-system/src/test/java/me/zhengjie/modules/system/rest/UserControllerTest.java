package me.zhengjie.modules.system.rest;

import me.zhengjie.modules.system.domain.User;
import me.zhengjie.modules.system.service.UserService;
import me.zhengjie.modules.system.service.dto.UserDto;
import me.zhengjie.modules.system.service.dto.UserQueryCriteria;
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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    private User testUser;
    private UserDto testUserDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setEnabled(true);

        testUserDto = new UserDto();
        testUserDto.setId(1L);
        testUserDto.setUsername("testuser");
        testUserDto.setEmail("test@example.com");
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:list"})
    void testQueryUser() throws Exception {
        PageResult<UserDto> pageResult = new PageResult<>();
        pageResult.setContent(Arrays.asList(testUserDto));
        pageResult.setTotalElements(1);

        when(userService.queryAll(any(UserQueryCriteria.class), any(Pageable.class)))
                .thenReturn(pageResult);

        mockMvc.perform(get("/api/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("testuser"));

        verify(userService).queryAll(any(UserQueryCriteria.class), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:add"})
    void testCreateUser() throws Exception {
        when(userService.create(any(User.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testUser)))
                .andExpect(status().isCreated());

        verify(userService).create(any(User.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:edit"})
    void testUpdateUser() throws Exception {
        doNothing().when(userService).update(any(User.class));

        mockMvc.perform(put("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testUser)))
                .andExpect(status().isNoContent());

        verify(userService).update(any(User.class));
    }

    @Test
    @WithMockUser(username = "admin")
    void testCenterUser() throws Exception {
        when(userService.findByName("admin")).thenReturn(testUser);
        doNothing().when(userService).updateCenter(any(User.class));

        mockMvc.perform(put("/api/users/center")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testUser)))
                .andExpect(status().isNoContent());

        verify(userService).updateCenter(any(User.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:del"})
    void testDeleteUser() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(2L));
        doNothing().when(userService).delete(anySet());

        mockMvc.perform(delete("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(userService).delete(anySet());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:edit"})
    void testResetPwd() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(2L));
        doNothing().when(userService).resetPwd(anySet());

        mockMvc.perform(put("/api/users/resetPwd")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(userService).resetPwd(anySet());
    }

    @Test
    @WithMockUser(username = "admin")
    void testUpdatePass() throws Exception {
        doNothing().when(userService).updatePass(anyString(), anyString());

        String passData = "{\"oldPass\":\"encrypted-old\",\"newPass\":\"encrypted-new\"}";

        mockMvc.perform(post("/api/users/updatePass/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(passData))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"user:list"})
    void testExportUser() throws Exception {
        mockMvc.perform(get("/api/users/download"))
                .andExpect(status().isOk());
    }
}
