package com.pms.propertymanagementsystem.security;

import com.pms.propertymanagementsystem.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.pms.propertymanagementsystem.common.Constants.*;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String USER_TOKEN_PREFIX = "user:token:";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.info("========== JWT Filter 开始 ==========");
        log.info("请求路径: {}", request.getRequestURI());
        log.info("请求方法: {}", request.getMethod());
        String token = extractToken(request);

        if (token != null && jwtUtil.validateToken(token)) {
            // 验证Redis中是否存在该token

            log.debug("提取的 Token: {}", token);
            log.debug("Token 长度: {}", token.length());
            String tokenKey = USER_TOKEN_PREFIX + token;
            Object tokenValue = redisTemplate.opsForValue().get(tokenKey);

            log.debug("Redis Key: {}", tokenKey);

            if (tokenValue != null) {
                Claims claims = jwtUtil.parseToken(token);
                Long userId = Long.valueOf(claims.getSubject());
                String username = claims.get("username", String.class);
                String role = claims.get("role", String.class);

                log.info("Token 解析成功 - userId: {}, username: {}, role: {}", userId, username, role);

                request.setAttribute(USER_ID, userId);
                request.setAttribute(USERNAME, username);
                request.setAttribute(ROLE, role);

                UserPrincipal userPrincipal = new UserPrincipal(userId, username, role);

                List<GrantedAuthority> authorities = new ArrayList<>();
                if(role != null && !role.isEmpty()){
                    authorities.add(new SimpleGrantedAuthority(role));
                    log.debug("添加权限: {}", role);
                }

                // 设置 Spring Security 认证信息
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userPrincipal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 以下接口不需要 JWT 验证
        String path = request.getRequestURI();
        return path.equals("/api/auth/login/step1")
            || path.equals("/api/auth/login/step2")
            || path.equals("/api/auth/register")
            || path.startsWith("/swagger-ui")
            || path.startsWith("/v3/api-docs")
            || path.equals("/swagger-ui.html")
            || path.startsWith("/webjars");
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(TOKEN_HEADER);
        if (bearerToken != null && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
