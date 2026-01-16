package com.it.luobotou.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardResponse {
    private Long id;
    private Long userId;
    private String nickname;
    private String avatar;
    private Integer score;
    private Integer hitCount;
    private Integer difficulty;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime gameDate;
    
    private Integer rank;
}
