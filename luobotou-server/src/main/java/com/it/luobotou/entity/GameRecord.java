package com.it.luobotou.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GameRecord {
    private Long id;
    private Long userId;
    private Integer score;
    private Integer hitCount;
    private Integer missCount;
    private BigDecimal accuracy;
    private Integer duration;
    private Integer difficulty;
    private String gameMode;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
}
