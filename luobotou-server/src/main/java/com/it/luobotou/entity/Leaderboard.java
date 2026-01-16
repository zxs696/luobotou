package com.it.luobotou.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Leaderboard {
    private Long id;
    private Long userId;
    private String nickname;
    private String avatar;
    private Integer score;
    private Integer hitCount;
    private Integer difficulty;
    private LocalDateTime gameDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
