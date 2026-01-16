package com.it.luobotou.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameRecordResponse {
    private Long id;
    private Integer score;
    private Integer hitCount;
    private Integer missCount;
    private BigDecimal accuracy;
    private Integer duration;
    private Integer difficulty;
    private String gameMode;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
}
