package me.zhengjie.modules.system.rest;

import me.zhengjie.modules.system.domain.Dept;
import me.zhengjie.modules.system.service.DeptService;
import me.zhengjie.modules.system.service.dto.DeptDto;
import me.zhengjie.modules.system.service.dto.DeptQueryCriteria;
import me.zhengjie.utils.PageResult;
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
public class DeptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeptService deptService;

    private Dept testDept;
    private DeptDto testDeptDto;

    @BeforeEach
    void setUp() {
        testDept = new Dept();
        testDept.setId(1L);
        testDept.setName("测试部门");
        testDept.setPid(0L);
        testDept.setEnabled(true);

        testDeptDto = new DeptDto();
        testDeptDto.setId(1L);
        testDeptDto.setName("测试部门");
        testDeptDto.setPid(0L);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:list"})
    void testQueryDept() throws Exception {
        List<DeptDto> depts = Arrays.asList(testDeptDto);
        when(deptService.queryAll(any(DeptQueryCriteria.class), anyBoolean()))
                .thenReturn(depts);

        mockMvc.perform(get("/api/dept"))
                .andExpect(status().isOk());

        verify(deptService).queryAll(any(DeptQueryCriteria.class), anyBoolean());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:add"})
    void testCreateDept() throws Exception {
        when(deptService.create(any(Dept.class))).thenReturn(testDept);

        mockMvc.perform(post("/api/dept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testDept)))
                .andExpect(status().isCreated());

        verify(deptService).create(any(Dept.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:edit"})
    void testUpdateDept() throws Exception {
        doNothing().when(deptService).update(any(Dept.class));

        mockMvc.perform(put("/api/dept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testDept)))
                .andExpect(status().isNoContent());

        verify(deptService).update(any(Dept.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:del"})
    void testDeleteDept() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(2L));
        doNothing().when(deptService).delete(anySet());

        mockMvc.perform(delete("/api/dept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(deptService).delete(anySet());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:list"})
    void testGetDeptSuperior() throws Exception {
        List<DeptDto> depts = Arrays.asList(testDeptDto);
        when(deptService.getSuperior(anyList(), any())).thenReturn(depts);

        mockMvc.perform(post("/api/dept/superior")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[1, 2]"))
                .andExpect(status().isOk());

        verify(deptService).getSuperior(anyList(), any());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:list"})
    void testGetDeptSuperiorWithExclude() throws Exception {
        List<DeptDto> depts = Arrays.asList(testDeptDto);
        when(deptService.getSuperior(anyList(), any())).thenReturn(depts);

        mockMvc.perform(post("/api/dept/superior")
                .param("exclude", "true")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[1]"))
                .andExpect(status().isOk());

        verify(deptService).getSuperior(anyList(), any());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"dept:list"})
    void testGetDeptChildren() throws Exception {
        List<DeptDto> children = Arrays.asList(testDeptDto);
        when(deptService.findByPid(anyLong())).thenReturn(children);

        mockMvc.perform(get("/api/dept/children")
                .param("id", "1"))
                .andExpect(status().isOk());

        verify(deptService).findByPid(1L);
    }
}
