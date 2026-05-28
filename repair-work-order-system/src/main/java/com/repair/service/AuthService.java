package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.LoginRequest;
import com.repair.dto.LoginResponse;
import com.repair.entity.LoginLog;
import com.repair.entity.User;
import com.repair.exception.BusinessException;
import com.repair.mapper.LoginLogMapper;
import com.repair.mapper.UserMapper;
import com.repair.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        try {
            User user = userMapper.selectOne(new QueryWrapper<User>()
                    .eq("username", request.getUsername())
                    .eq("deleted", 0));

            if (user == null) {
             recordLoginLog(request.getUsername(), "failed", "User not found", httpRequest);
                throw new BusinessException(401, "Invalid username or password");
        }

            if (user.getStatus() == 0) {
                recordLoginLog(request.getUsername(), "failed", "User inactive", httpRequest);
                throw new BusinessException(401, "User account is inactive");
            }

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                recordLoginLog(request.getUsername(), "failed", "Invalid password", httpRequest);
            throw new BusinessException(401, "Invalid username or password");
            }

            String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
          String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);

          recordLoginLog(user.getUsername(), "success", null, httpRequest);

            return LoginResponse.builder()
                 .userId(user.getId())
                    .username(user.getUsername())
                    .realName(user.getRealName())
                .token(token)
                    .refreshToken(refreshToken)
               .expiresIn(86400000L)
                    .build();

        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Login error: ", ex);
            throw new BusinessException("Login failed");
        }
    }

    private void recordLoginLog(String username, String status, String reason, HttpServletRequest request) {
        try {
          LoginLog log = LoginLog.builder()
             .username(username)
                    .loginStatus(status)
                .failureReason(reason)
           .ipAddress(getClientIp(request))
          .userAgent(request.getHeader("User-Agent"))
                .loginTime(LocalDateTime.now())
                .build();
            loginLogMapper.insert(log);
        } catch (Exception ex) {
          log.error("Failed to record login log: ", ex);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
