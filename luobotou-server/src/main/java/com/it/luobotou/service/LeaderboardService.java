package com.it.luobotou.service;

import com.it.luobotou.dto.response.LeaderboardResponse;
import com.it.luobotou.entity.Leaderboard;
import com.it.luobotou.mapper.LeaderboardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderboardService {

    @Autowired
    private LeaderboardMapper leaderboardMapper;

    // 排行榜完全实时，不使用缓存
    public List<LeaderboardResponse> getLeaderboard(Integer difficulty, int limit) {
        List<Leaderboard> leaderboardList = leaderboardMapper.findByDifficulty(difficulty, limit);
        List<LeaderboardResponse> responses = new ArrayList<>();

        for (int i = 0; i < leaderboardList.size(); i++) {
            Leaderboard item = leaderboardList.get(i);
            LeaderboardResponse response = new LeaderboardResponse();
            response.setId(item.getId());
            response.setUserId(item.getUserId());
            response.setNickname(item.getNickname());
            response.setAvatar(item.getAvatar());
            response.setScore(item.getScore());
            response.setHitCount(item.getHitCount());
            response.setDifficulty(item.getDifficulty());
            response.setGameDate(item.getGameDate());
            response.setRank(i + 1);
            responses.add(response);
        }

        return responses;
    }

    public Integer getUserRank(Long userId, Integer difficulty) {
        return leaderboardMapper.getUserRank(userId, difficulty);
    }
}
