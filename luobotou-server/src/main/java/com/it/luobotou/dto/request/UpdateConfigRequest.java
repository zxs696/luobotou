package com.it.luobotou.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateConfigRequest {
    @NotNull(message = "难度不能为空")
    private Integer difficulty;

    private Integer moleDuration;
    private Integer moleInterval;
    private Integer gameDuration;
    private Integer hitsoundEnabled;
    private Integer bgmEnabled;
}
