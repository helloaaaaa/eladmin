package me.zhengjie.modules.system.rest;

import me.zhengjie.modules.system.domain.Menu;
import me.zhengjie.modules.system.service.MenuService;
import me.zhengjie.modules.system.service.dto.MenuDto;
import me.zhengjie.modules.system.service.dto.MenuQueryCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
public class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MenuService menuService;

    private Menu testMenu;
    private MenuDto testMenuDto;

    @BeforeEach
    void setUp() {
        testMenu = new Menu();
        testMenu.setId(1L);
        testMenu.setTitle("测试菜单");
        testMenu.setPath("/test");
        testMenu.setComponent("test/index");
        testMenu.setPid(0L);
        testMenu.setMenuSort(1);

        testMenuDto = new MenuDto();
        testMenuDto.setId(1L);
        testMenuDto.setTitle("测试菜单");
        testMenuDto.setPath("/test");
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:list"})
    void testQueryMenu() throws Exception {
        List<MenuDto> menus = Arrays.asList(testMenuDto);
        when(menuService.queryAll(any(MenuQueryCriteria.class), anyBoolean()))
                .thenReturn(menus);

        mockMvc.perform(get("/api/menus"))
                .andExpect(status().isOk());

        verify(menuService).queryAll(any(MenuQueryCriteria.class), anyBoolean());
    }

    @Test
    @WithMockUser(username = "admin")
    void testGetMenusTree() throws Exception {
        List<MenuDto> menus = Arrays.asList(testMenuDto);
        when(menuService.getMenusTree(anyLong())).thenReturn(menus);

        mockMvc.perform(get("/api/menus/lazy")
                .param("pid", "0"))
                .andExpect(status().isOk());

        verify(menuService).getMenusTree(0L);
    }

    @Test
    @WithMockUser(username = "admin")
    void testBuildMenus() throws Exception {
        List<MenuDto> menus = Arrays.asList(testMenuDto);
        when(menuService.findByRoles(anyList())).thenReturn(menus);
        when(menuService.buildTree(anyList())).thenReturn(menus);
        when(menuService.buildMenus(anyList())).thenReturn(menus);

        mockMvc.perform(get("/api/menus/build"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:add"})
    void testCreateMenu() throws Exception {
        when(menuService.create(any(Menu.class))).thenReturn(testMenu);

        mockMvc.perform(post("/api/menus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testMenu)))
                .andExpect(status().isCreated());

        verify(menuService).create(any(Menu.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:edit"})
    void testUpdateMenu() throws Exception {
        doNothing().when(menuService).update(any(Menu.class));

        mockMvc.perform(put("/api/menus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testMenu)))
                .andExpect(status().isNoContent());

        verify(menuService).update(any(Menu.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:del"})
    void testDeleteMenu() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(2L));
        doNothing().when(menuService).delete(anySet());

        mockMvc.perform(delete("/api/menus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(menuService).delete(anySet());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:list"})
    void testGetMenuSuperior() throws Exception {
        List<MenuDto> menus = Arrays.asList(testMenuDto);
        when(menuService.getSuperior(anyList(), any())).thenReturn(menus);

        mockMvc.perform(post("/api/menus/superior")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[1, 2]"))
                .andExpect(status().isOk());

        verify(menuService).getSuperior(anyList(), any());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"menu:list"})
    void testGetMenuChildren() throws Exception {
        List<MenuDto> children = Arrays.asList(testMenuDto);
        when(menuService.findByPid(anyLong())).thenReturn(children);

        mockMvc.perform(get("/api/menus/child")
                .param("id", "1"))
                .andExpect(status().isOk());

        verify(menuService).findByPid(1L);
    }
}
