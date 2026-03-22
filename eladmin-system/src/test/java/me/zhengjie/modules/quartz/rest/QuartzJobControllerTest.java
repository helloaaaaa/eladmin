package me.zhengjie.modules.quartz.rest;

import me.zhengjie.modules.quartz.domain.QuartzJob;
import me.zhengjie.modules.quartz.service.QuartzJobService;
import me.zhengjie.modules.quartz.service.dto.JobQueryCriteria;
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
public class QuartzJobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QuartzJobService quartzJobService;

    private QuartzJob testJob;

    @BeforeEach
    void setUp() {
        testJob = new QuartzJob();
        testJob.setId(1L);
        testJob.setJobName("测试任务");
        testJob.setBeanName("testTask");
        testJob.setMethodName("run");
        testJob.setCronExpression("0 0 * * * ?");
        testJob.setDescription("每小时执行一次");
        testJob.setIsPause(false);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:list"})
    void testQueryQuartzJob() throws Exception {
        PageResult<QuartzJob> pageResult = new PageResult<>();
        pageResult.setContent(Arrays.asList(testJob));
        pageResult.setTotalElements(1);

        when(quartzJobService.queryAll(any(JobQueryCriteria.class), any(Pageable.class)))
                .thenReturn(pageResult);

        mockMvc.perform(get("/api/jobs")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].jobName").value("测试任务"));

        verify(quartzJobService).queryAll(any(JobQueryCriteria.class), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:add"})
    void testCreateQuartzJob() throws Exception {
        when(quartzJobService.create(any(QuartzJob.class))).thenReturn(testJob);

        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testJob)))
                .andExpect(status().isCreated());

        verify(quartzJobService).create(any(QuartzJob.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:add"})
    void testCreateQuartzJobWithIdShouldFail() throws Exception {
        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testJob)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:edit"})
    void testUpdateQuartzJob() throws Exception {
        doNothing().when(quartzJobService).update(any(QuartzJob.class));

        mockMvc.perform(put("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(testJob)))
                .andExpect(status().isNoContent());

        verify(quartzJobService).update(any(QuartzJob.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:edit"})
    void testUpdateQuartzJobStatus() throws Exception {
        when(quartzJobService.findById(1L)).thenReturn(testJob);
        doNothing().when(quartzJobService).updateIsPause(any(QuartzJob.class));

        mockMvc.perform(put("/api/jobs/1"))
                .andExpect(status().isNoContent());

        verify(quartzJobService).findById(1L);
        verify(quartzJobService).updateIsPause(any(QuartzJob.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:edit"})
    void testExecutionQuartzJob() throws Exception {
        when(quartzJobService.findById(1L)).thenReturn(testJob);
        doNothing().when(quartzJobService).execution(any(QuartzJob.class));

        mockMvc.perform(put("/api/jobs/exec/1"))
                .andExpect(status().isNoContent());

        verify(quartzJobService).findById(1L);
        verify(quartzJobService).execution(any(QuartzJob.class));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:del"})
    void testDeleteQuartzJob() throws Exception {
        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 2L));
        doNothing().when(quartzJobService).delete(anySet());

        mockMvc.perform(delete("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(ids)))
                .andExpect(status().isOk());

        verify(quartzJobService).delete(anySet());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"timing:add"})
    void testCreateQuartzJobWithInvalidBean() throws Exception {
        QuartzJob invalidJob = new QuartzJob();
        invalidJob.setJobName("无效任务");
        invalidJob.setBeanName("invalidBean");
        invalidJob.setMethodName("run");
        invalidJob.setCronExpression("0 0 * * * ?");
        invalidJob.setDescription("测试");

        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(invalidJob)))
                .andExpect(status().isBadRequest());
    }
}
