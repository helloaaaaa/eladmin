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
package me.zhengjie.modules.security.rest;

import cn.hutool.core.util.IdUtil;
import com.wf.captcha.base.Captcha;
import lombok.var;
import me.zhengjie.config.properties.RsaProperties;
import me.zhengjie.modules.security.config.SecurityProperties;
import me.zhengjie.modules.security.config.CaptchaConfig;
import me.zhengjie.modules.security.config.LoginProperties;
import me.zhengjie.modules.security.security.TokenProvider;
import me.zhengjie.modules.security.service.OnlineUserService;
import me.zhengjie.modules.security.service.UserDetailsServiceImpl;
import me.zhengjie.modules.security.service.dto.AuthUserDto;
import me.zhengjie.modules.security.service.dto.JwtUserDto;
import me.zhengjie.utils.RedisUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认证模块单元测试
 */
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private SecurityProperties properties;

    @Mock
    private RedisUtils redisUtils;

    @Mock
    private OnlineUserService onlineUserService;

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private LoginProperties loginProperties;

    @Mock
    private CaptchaConfig captchaConfig;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @InjectMocks
    private AuthController authController;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private JwtUserDto jwtUserDto;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();

        // 初始化测试用户
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        jwtUserDto = new JwtUserDto(
                1L,
                "admin",
                "admin@example.com",
                "encodedPassword",
                true,
                null,
                authorities
        );
    }

    /**
     * 测试获取验证码
     */
    @Test
    void testGetCode() {
        // Arrange
        Captcha captcha = mock(Captcha.class);
        when(captchaConfig.getCaptcha()).thenReturn(captcha);
        when(captcha.text()).thenReturn("1234");
        when(captcha.toBase64()).thenReturn("base64Image");
        when(captcha.getCharType()).thenReturn(1);
        when(properties.getCodeKey()).thenReturn("code-key-");
        String uuid = "code-key-" + IdUtil.simpleUUID();

        // Act
        var result = authController.getCode();

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getStatusCodeValue());
        verify(redisUtils, times(1)).set(anyString(), anyString(), anyLong(), any());
    }

    /**
     * 测试获取用户信息
     */
    @Test
    void testGetUserInfo() {
        // Arrange
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(jwtUserDto);
        SecurityContextHolder.setContext(securityContext);

        // Act
        var result = authController.getUserInfo();

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getStatusCodeValue());
        UserDetails userDetails = result.getBody();
        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
    }

    /**
     * 测试退出登录
     */
    @Test
    void testLogout() {
        // Arrange
        String token = "Bearer test-token-12345";
        request.addHeader("Authorization", token);
        when(tokenProvider.getToken(any())).thenReturn("test-token-12345");
        doNothing().when(onlineUserService).logout(anyString());

        // Act
        var result = authController.logout(request);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getStatusCodeValue());
        verify(onlineUserService, times(1)).logout(eq("test-token-12345"));
    }

    /**
     * 测试登录授权 - 验证码错误场景
     */
    @Test
    void testLogin_WrongCaptcha() throws Exception {
        // Arrange
        AuthUserDto authUser = new AuthUserDto();
        authUser.setUsername("admin");
        authUser.setPassword("encrypted-password");
        authUser.setCode("wrong-code");
        authUser.setUuid("test-uuid");

        when(redisUtils.get(anyString(), eq(String.class))).thenReturn("correct-code");
        doNothing().when(redisUtils).del(anyString());

        // Act & Assert
        assertThrows(Exception.class, () -> authController.login(authUser, request));
        verify(userDetailsService, never()).loadUserByUsername(anyString());
    }

    /**
     * 测试登录授权 - 验证码过期场景
     */
    @Test
    void testLogin_ExpiredCaptcha() throws Exception {
        // Arrange
        AuthUserDto authUser = new AuthUserDto();
        authUser.setUsername("admin");
        authUser.setPassword("encrypted-password");
        authUser.setCode("1234");
        authUser.setUuid("test-uuid");

        when(redisUtils.get(anyString(), eq(String.class))).thenReturn(null);
        doNothing().when(redisUtils).del(anyString());

        // Act & Assert
        assertThrows(Exception.class, () -> authController.login(authUser, request));
        verify(userDetailsService, never()).loadUserByUsername(anyString());
    }

    /**
     * 测试登录授权 - 密码错误场景
     */
    @Test
    void testLogin_WrongPassword() throws Exception {
        // Arrange
        AuthUserDto authUser = new AuthUserDto();
        authUser.setUsername("admin");
        authUser.setPassword("encrypted-wrong-password");
        authUser.setCode("1234");
        authUser.setUuid("test-uuid");

        when(redisUtils.get(anyString(), eq(String.class))).thenReturn("1234");
        doNothing().when(redisUtils).del(anyString());
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(jwtUserDto);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(Exception.class, () -> authController.login(authUser, request));
    }

    /**
     * 测试登录授权 - 单用户登录场景
     */
    @Test
    void testLogin_SingleLogin() throws Exception {
        // Arrange
        AuthUserDto authUser = new AuthUserDto();
        authUser.setUsername("admin");
        authUser.setPassword("encrypted-correct-password");
        authUser.setCode("1234");
        authUser.setUuid("test-uuid");

        when(redisUtils.get(anyString(), eq(String.class))).thenReturn("1234");
        doNothing().when(redisUtils).del(anyString());
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(jwtUserDto);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(tokenProvider.createToken(any())).thenReturn("generated-jwt-token");
        when(properties.getTokenStartWith()).thenReturn("Bearer ");
        when(loginProperties.isSingleLogin()).thenReturn(true);
        doNothing().when(onlineUserService).kickOutForUsername(anyString());
        doNothing().when(onlineUserService).save(any(), anyString(), any());

        // Act
        var result = authController.login(authUser, request);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getStatusCodeValue());
        verify(onlineUserService, times(1)).kickOutForUsername("admin");
        verify(onlineUserService, times(1)).save(eq(jwtUserDto), eq("generated-jwt-token"), any());
    }
}
