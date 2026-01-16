package com.it.luobotou.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitScoreRequest {
    @NotNull(message = "分数不能为空")
    private Integer score;

    @NotNull(message = "命中次数不能为空")
    private Integer hitCount;

    @NotNull(message = "未命中次数不能为空")
    private Integer missCount;

    @NotNull(message = "游戏时长不能为空")
    private Integer duration;

    @NotNull(message = "难度不能为空")
    private Integer difficulty;

    private String gameMode;

    private String startedAt;

    private String endedAt;
}
