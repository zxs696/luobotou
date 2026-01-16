package com.it.luobotou.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private Integer totalGames;
    private Integer highestScore;
    private Double averageAccuracy;  // 平均命中率
    private Integer rank;  // 排行榜排名
    private java.time.LocalDateTime createdAt;  // 注册时间
}
