package com.it.luobotou.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GameConfig {
    private Long id;
    private Long userId;
    private Integer difficulty;
    private Integer moleDuration;
    private Integer moleInterval;
    private Integer gameDuration;
    private Integer hitsoundEnabled;
    private Integer bgmEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
