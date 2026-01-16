package com.it.luobotou.controller;

import com.it.luobotou.common.Result;
import com.it.luobotou.dto.response.LeaderboardResponse;
import com.it.luobotou.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    @GetMapping
    public Result<List<LeaderboardResponse>> getLeaderboard(
            @RequestParam(defaultValue = "2") Integer difficulty,
            @RequestParam(defaultValue = "10") int limit) {
        List<LeaderboardResponse> leaderboard = leaderboardService.getLeaderboard(difficulty, limit);
        return Result.success(leaderboard);
    }

    @GetMapping("/rank")
    public Result<Integer> getUserRank(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "2") Integer difficulty) {
        Integer rank = leaderboardService.getUserRank(userId, difficulty);
        return Result.success(rank);
    }
}
