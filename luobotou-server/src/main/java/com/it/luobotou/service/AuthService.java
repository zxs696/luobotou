package com.it.luobotou.service;

import com.it.luobotou.dto.request.LoginRequest;
import com.it.luobotou.dto.request.RefreshTokenRequest;
import com.it.luobotou.dto.request.RegisterRequest;
import com.it.luobotou.dto.response.LoginResponse;
import com.it.luobotou.entity.User;
import com.it.luobotou.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";
    private static final String LOGIN_FAIL_PREFIX = "login:fail:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh:token:";
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOCK_TIME_MINUTES = 30;

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String lockKey = LOGIN_FAIL_PREFIX + username;

        Object attemptsObj = redisTemplate.opsForValue().get(lockKey);
        Long attempts = attemptsObj != null ? Long.valueOf(attemptsObj.toString()) : null;
        
        if (attempts != null && attempts >= MAX_LOGIN_ATTEMPTS) {
            Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.MINUTES);
            throw new RuntimeException("账号已锁定，请" + ttl + "分钟后再试");
        }

        User user = userService.findByUsername(username);
        if (user == null) {
            recordLoginFailure(username);
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            recordLoginFailure(username);
            throw new RuntimeException("用户名或密码错误");
        }

        clearLoginFailures(username);

        String token = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        storeRefreshToken(user.getId(), refreshToken);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());

        return response;
    }

    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("刷新令牌无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);

        if (!validateRefreshToken(userId, refreshToken)) {
            throw new RuntimeException("刷新令牌无效");
        }

        User user = userService.findById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("用户不存在或已被禁用");
        }

        String newToken = jwtUtil.generateToken(userId);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId);

        revokeRefreshToken(userId, refreshToken);
        storeRefreshToken(userId, newRefreshToken);

        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());

        return response;
    }

    private void storeRefreshToken(Long userId, String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        redisTemplate.opsForValue().set(key, refreshToken, 7, TimeUnit.DAYS);
    }

    private boolean validateRefreshToken(Long userId, String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        String storedToken = (String) redisTemplate.opsForValue().get(key);
        return refreshToken.equals(storedToken);
    }

    private void revokeRefreshToken(Long userId, String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        redisTemplate.delete(key);
    }

    private void recordLoginFailure(String username) {
        String lockKey = LOGIN_FAIL_PREFIX + username;
        Long attempts = redisTemplate.opsForValue().increment(lockKey);
        
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(lockKey, LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        }
        
        if (attempts != null && attempts >= MAX_LOGIN_ATTEMPTS) {
            redisTemplate.expire(lockKey, LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        }
    }

    private void clearLoginFailures(String username) {
        String lockKey = LOGIN_FAIL_PREFIX + username;
        redisTemplate.delete(lockKey);
    }

    public void register(RegisterRequest request) {
        User existingUser = userService.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);

        userService.register(user);
    }

    public void logout(String token) {
        Long userId = jwtUtil.getUserIdFromToken(token);
        Long expirationTime = jwtUtil.getExpiration(token);
        Long ttl = expirationTime - System.currentTimeMillis();

        if (ttl > 0) {
            String blacklistKey = TOKEN_BLACKLIST_PREFIX + userId;
            redisTemplate.opsForSet().add(blacklistKey, token);
            redisTemplate.expire(blacklistKey, ttl, TimeUnit.MILLISECONDS);
        }

        revokeRefreshToken(userId, token);
    }

    public boolean isTokenBlacklisted(String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            String blacklistKey = TOKEN_BLACKLIST_PREFIX + userId;
            return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(blacklistKey, token));
        } catch (Exception e) {
            return false;
        }
    }
}
