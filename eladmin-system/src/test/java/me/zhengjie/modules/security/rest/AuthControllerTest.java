package me.zhengjie.modules.security.rest;

import me.zhengjie.modules.security.config.CaptchaConfig;
import me.zhengjie.modules.security.config.SecurityProperties;
import me.zhengjie.modules.security.security.TokenProvider;
import me.zhengjie.modules.security.service.OnlineUserService;
import me.zhengjie.modules.security.service.UserDetailsServiceImpl;
import me.zhengjie.modules.security.service.dto.AuthUserDto;
import me.zhengjie.modules.security.service.dto.JwtUserDto;
import me.zhengjie.utils.RedisUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import com.alibaba.fastjson2.JSON;
import com.wf.captcha.SpecCaptcha;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RedisUtils redisUtils;

    @MockBean
    private OnlineUserService onlineUserService;

    @MockBean
    private TokenProvider tokenProvider;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @MockBean
    private CaptchaConfig captchaConfig;

    @MockBean
    private SecurityProperties securityProperties;

    private AuthUserDto authUserDto;
    private JwtUserDto jwtUserDto;

    @BeforeEach
    void setUp() {
        authUserDto = new AuthUserDto();
        authUserDto.setUsername("admin");
        authUserDto.setPassword("encrypted-password");
        authUserDto.setCode("1234");
        authUserDto.setUuid("test-uuid");

        jwtUserDto = new JwtUserDto();
        jwtUserDto.setUsername("admin");
        jwtUserDto.setAuthorities(Arrays.asList(new SimpleGrantedAuthority("admin")));
    }

    @Test
    void testLoginSuccess() throws Exception {
        when(redisUtils.get(anyString(), eq(String.class))).thenReturn("1234");
        doNothing().when(redisUtils).del(anyString());
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(jwtUserDto);
        when(tokenProvider.createToken(any(JwtUserDto.class))).thenReturn("test-token");
        when(securityProperties.getTokenStartWith()).thenReturn("Bearer ");
        doNothing().when(onlineUserService).save(any(), anyString(), any());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(authUserDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user").exists());

        verify(redisUtils).get(anyString(), eq(String.class));
        verify(userDetailsService).loadUserByUsername("admin");
    }

    @Test
    void testLoginWithInvalidCode() throws Exception {
        authUserDto.setCode("wrong-code");
        when(redisUtils.get(anyString(), eq(String.class))).thenReturn("1234");
        doNothing().when(redisUtils).del(anyString());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(authUserDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLoginWithExpiredCode() throws Exception {
        when(redisUtils.get(anyString(), eq(String.class))).thenReturn(null);
        doNothing().when(redisUtils).del(anyString());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(authUserDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetCode() throws Exception {
        SpecCaptcha captcha = new SpecCaptcha();
        captcha.setCharType(2);
        
        when(captchaConfig.getCaptcha()).thenReturn(captcha);
        when(securityProperties.getCodeKey()).thenReturn("code-key-");
        when(redisUtils.set(anyString(), anyString(), anyLong(), any(TimeUnit.class))).thenReturn(true);

        mockMvc.perform(get("/auth/code"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.img").exists())
                .andExpect(jsonPath("$.uuid").exists());

        verify(redisUtils).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    @Test
    void testLogout() throws Exception {
        when(tokenProvider.getToken(any())).thenReturn("test-token");
        doNothing().when(onlineUserService).logout(anyString());

        mockMvc.perform(delete("/auth/logout"))
                .andExpect(status().isOk());

        verify(onlineUserService).logout(anyString());
    }

    @Test
    void testGetUserInfo() throws Exception {
        mockMvc.perform(get("/auth/info"))
                .andExpect(status().isOk());
    }
}
