package com.it.luobotou.service;

import com.it.luobotou.dto.request.SubmitScoreRequest;
import com.it.luobotou.dto.response.GameConfigResponse;
import com.it.luobotou.dto.response.GameRecordResponse;
import com.it.luobotou.entity.GameConfig;
import com.it.luobotou.entity.GameRecord;
import com.it.luobotou.entity.Leaderboard;
import com.it.luobotou.entity.User;
import com.it.luobotou.mapper.GameConfigMapper;
import com.it.luobotou.mapper.GameRecordMapper;
import com.it.luobotou.mapper.LeaderboardMapper;
import com.it.luobotou.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameService {

    @Autowired
    private GameRecordMapper gameRecordMapper;

    @Autowired
    private GameConfigMapper gameConfigMapper;

    @Autowired
    private LeaderboardMapper leaderboardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String LEADERBOARD_CACHE_KEY = "leaderboard:difficulty:";

    @Transactional
    public void submitScore(Long userId, SubmitScoreRequest request) {
        GameRecord record = new GameRecord();
        record.setUserId(userId);
        record.setScore(request.getScore());
        record.setHitCount(request.getHitCount());
        record.setMissCount(request.getMissCount());
        record.setDuration(request.getDuration());
        record.setDifficulty(request.getDifficulty());
        record.setGameMode(request.getGameMode());
        
        if (request.getStartedAt() != null && request.getEndedAt() != null) {
            try {
                record.setStartedAt(LocalDateTime.parse(request.getStartedAt()));
                record.setEndedAt(LocalDateTime.parse(request.getEndedAt()));
            } catch (Exception e) {
                System.err.println("时间格式解析失败，使用默认时间计算: " + e.getMessage());
                record.setStartedAt(LocalDateTime.now().minusSeconds(request.getDuration()));
                record.setEndedAt(LocalDateTime.now());
            }
        } else {
            record.setStartedAt(LocalDateTime.now().minusSeconds(request.getDuration()));
            record.setEndedAt(LocalDateTime.now());
        }

        int totalHits = request.getHitCount() + request.getMissCount();
        if (totalHits > 0) {
            BigDecimal accuracy = new BigDecimal(request.getHitCount())
                    .divide(new BigDecimal(totalHits), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP);
            record.setAccuracy(accuracy);
        }

        gameRecordMapper.insert(record);

        updateLeaderboard(userId, request);
        clearLeaderboardCache(request.getDifficulty());
    }

    private void updateLeaderboard(Long userId, SubmitScoreRequest request) {
        User user = userMapper.findById(userId);
        Leaderboard existing = leaderboardMapper.findByUserIdAndDifficulty(userId, request.getDifficulty());

        if (existing == null || request.getScore() > existing.getScore()) {
            Leaderboard leaderboard = new Leaderboard();
            leaderboard.setUserId(userId);
            leaderboard.setNickname(user.getNickname());
            leaderboard.setAvatar(user.getAvatar());
            leaderboard.setScore(request.getScore());
            leaderboard.setHitCount(request.getHitCount());
            leaderboard.setDifficulty(request.getDifficulty());
            leaderboard.setGameDate(LocalDateTime.now());

            leaderboardMapper.insertOrUpdate(leaderboard);
        }
    }

    private void clearLeaderboardCache(Integer difficulty) {
        String cacheKey = LEADERBOARD_CACHE_KEY + difficulty;
        redisTemplate.delete(cacheKey);
    }

    public List<GameRecordResponse> getGameHistory(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<GameRecord> records = gameRecordMapper.findByUserId(userId, pageSize, offset);

        List<GameRecordResponse> responses = new ArrayList<>();
        for (GameRecord record : records) {
            GameRecordResponse response = new GameRecordResponse();
            response.setId(record.getId());
            response.setScore(record.getScore());
            response.setHitCount(record.getHitCount());
            response.setMissCount(record.getMissCount());
            response.setAccuracy(record.getAccuracy());
            response.setDuration(record.getDuration());
            response.setDifficulty(record.getDifficulty());
            response.setGameMode(record.getGameMode());
            response.setCreatedAt(record.getCreatedAt());
            responses.add(response);
        }

        return responses;
    }

    public int getGameHistoryCount(Long userId) {
        return gameRecordMapper.countByUserId(userId);
    }

    @Cacheable(value = "gameConfig", key = "#userId + ':' + #difficulty", unless = "#result == null")
    public GameConfigResponse getGameConfig(Long userId, Integer difficulty) {
        GameConfig config = gameConfigMapper.findByUserId(userId);
        if (config == null) {
            config = gameConfigMapper.findDefaultByDifficulty(difficulty);
        }

        GameConfigResponse response = new GameConfigResponse();
        response.setDifficulty(config.getDifficulty());
        response.setMoleDuration(config.getMoleDuration());
        response.setMoleInterval(config.getMoleInterval());
        response.setGameDuration(config.getGameDuration());
        response.setHitsoundEnabled(config.getHitsoundEnabled());
        response.setBgmEnabled(config.getBgmEnabled());

        return response;
    }

    @CacheEvict(value = "gameConfig", key = "#userId + ':' + #difficulty")
    public void updateGameConfig(Long userId, Integer difficulty, Integer moleDuration,
                                   Integer moleInterval, Integer gameDuration, Integer hitsoundEnabled, Integer bgmEnabled) {
        GameConfig config = gameConfigMapper.findByUserId(userId);
        if (config == null) {
            config = new GameConfig();
            config.setUserId(userId);
            config.setDifficulty(difficulty);
            config.setMoleDuration(moleDuration);
            config.setMoleInterval(moleInterval);
            config.setGameDuration(gameDuration);
            config.setHitsoundEnabled(hitsoundEnabled);
            config.setBgmEnabled(bgmEnabled);
            gameConfigMapper.insert(config);
        } else {
            config.setDifficulty(difficulty);
            config.setMoleDuration(moleDuration);
            config.setMoleInterval(moleInterval);
            config.setGameDuration(gameDuration);
            config.setHitsoundEnabled(hitsoundEnabled);
            config.setBgmEnabled(bgmEnabled);
            gameConfigMapper.updateByUserId(config);
        }
    }
}
