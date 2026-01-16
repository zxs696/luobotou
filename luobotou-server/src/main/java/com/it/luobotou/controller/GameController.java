package com.it.luobotou.controller;

import com.it.luobotou.common.Result;
import com.it.luobotou.dto.request.SubmitScoreRequest;
import com.it.luobotou.dto.request.UpdateConfigRequest;
import com.it.luobotou.dto.response.GameConfigResponse;
import com.it.luobotou.dto.response.GameRecordResponse;
import com.it.luobotou.service.GameService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game")
public class GameController {

    @Autowired
    private GameService gameService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }

    @PostMapping("/submit")
    public Result<?> submitScore(@Valid @RequestBody SubmitScoreRequest request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        gameService.submitScore(userId, request);
        return Result.success("分数提交成功");
    }

    @GetMapping("/history")
    public Result<List<GameRecordResponse>> getGameHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        List<GameRecordResponse> history = gameService.getGameHistory(userId, page, pageSize);
        return Result.success(history);
    }

    @GetMapping("/history/count")
    public Result<Integer> getGameHistoryCount(HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        int count = gameService.getGameHistoryCount(userId);
        return Result.success(count);
    }

    @GetMapping("/config")
    public Result<GameConfigResponse> getGameConfig(
            @RequestParam(defaultValue = "2") Integer difficulty,
            HttpServletRequest request) {
        // 允许未登录用户访问，此时 userId 为 null，返回默认配置
        Long userId = getCurrentUserId();
        GameConfigResponse config = gameService.getGameConfig(userId, difficulty);
        return Result.success(config);
    }

    @PutMapping("/config")
    public Result<?> updateGameConfig(@Valid @RequestBody UpdateConfigRequest request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        gameService.updateGameConfig(
                userId,
                request.getDifficulty(),
                request.getMoleDuration(),
                request.getMoleInterval(),
                request.getGameDuration(),
                request.getHitsoundEnabled(),
                request.getBgmEnabled()
        );
        return Result.success("配置更新成功");
    }
}
