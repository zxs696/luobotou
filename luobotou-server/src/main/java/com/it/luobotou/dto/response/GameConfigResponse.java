package com.it.luobotou.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameConfigResponse {
    private Integer difficulty;
    private Integer moleDuration;
    private Integer moleInterval;
    private Integer gameDuration;
    private Integer hitsoundEnabled;
    private Integer bgmEnabled;
}
