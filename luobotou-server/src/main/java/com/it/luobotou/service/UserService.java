package com.it.luobotou.service;

import com.it.luobotou.dto.response.UserInfoResponse;
import com.it.luobotou.entity.User;
import com.it.luobotou.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @CacheEvict(value = "user", key = "#user.id")
    public User register(User user) {
        userMapper.insert(user);
        return user;
    }

    @Cacheable(value = "user", key = "'username:' + #username", unless = "#result == null")
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Cacheable(value = "user", key = "#id", unless = "#result == null")
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    @Caching(evict = {
        @CacheEvict(value = "user", key = "#user.id"),
        @CacheEvict(value = "user", key = "#user.id + ':info'")
    })
    public void update(User user) {
        userMapper.update(user);
    }

    @Caching(evict = {
        @CacheEvict(value = "user", key = "#id"),
        @CacheEvict(value = "user", key = "'username:' + #username")
    })
    public void updatePassword(Long id, String username, String password) {
        userMapper.updatePassword(id, password);
    }

    @Cacheable(value = "user", key = "#userId + ':info'", unless = "#result == null")
    public UserInfoResponse getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }

        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setCreatedAt(user.getCreatedAt());
        response.setTotalGames(userMapper.countGameRecords(userId));
        response.setHighestScore(userMapper.getHighestScore(userId));
        
        // 计算平均命中率，保留两位小数
        Double avgAccuracy = userMapper.getAverageAccuracy(userId);
        response.setAverageAccuracy(avgAccuracy != null ? Math.round(avgAccuracy * 100.0) / 100.0 : 0.0);
        
        // 获取排行榜排名
        Integer rank = userMapper.getUserRank(userId);
        response.setRank(rank);

        return response;
    }

    @Caching(evict = {
        @CacheEvict(value = "user", key = "#userId"),
        @CacheEvict(value = "user", key = "#userId + ':info'")
    })
    public void deleteUser(Long userId) {
        // 先删除用户相关的游戏记录
        userMapper.deleteGameRecordsByUserId(userId);
        // 删除排行榜记录
        userMapper.deleteLeaderboardByUserId(userId);
        // 最后删除用户
        userMapper.deleteById(userId);
    }
}
