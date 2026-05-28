package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.repair.config.WechatConfig;
import com.repair.dto.LoginResponse;
import com.repair.dto.WechatLoginRequest;
import com.repair.entity.User;
import com.repair.exception.BusinessException;
import com.repair.mapper.UserMapper;
import com.repair.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class WechatAuthService {

    @Autowired
    private WechatConfig wechatConfig;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public LoginResponse wechatLogin(WechatLoginRequest request) {
        try {
            String openid = getOpenidFromCode(request.getCode());

            User user = userMapper.selectOne(new QueryWrapper<User>()
            .eq("wechat_openid", openid)
                    .eq("deleted", 0));

            if (user == null) {
         user = createUserFromWechat(openid);
            }

            if (user.getStatus() == 0) {
                throw new BusinessException(401, "User account is inactive");
            }

            String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

            user.setLastLoginTime(LocalDateTime.now());
          userMapper.updateById(user);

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
            log.error("WeChat login error: ", ex);
            throw new BusinessException("WeChat login failed");
        }
    }

    private String getOpenidFromCode(String code) throws Exception {
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                wechatConfig.getAppId(),
                wechatConfig.getAppSecret(),
                code
        );

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            String response = EntityUtils.toString(httpClient.execute(httpGet).getEntity());
            JsonNode jsonNode = objectMapper.readTree(response);

            if (jsonNode.has("errcode")) {
        throw new BusinessException("WeChat authentication failed");
            }

            return jsonNode.get("openid").asText();
        }
    }

    private User createUserFromWechat(String openid) {
        User user = User.builder()
                .username("wechat_" + openid)
          .password("")
                .wechatOpenid(openid)
                .status(1)
                .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
            .deleted(0)
         .build();

      userMapper.insert(user);
        return user;
    }
}
