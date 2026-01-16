package com.it.luobotou.mapper;

import com.it.luobotou.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users(username, password, nickname, email, phone) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{email}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);

    @Update("<script>" +
            "UPDATE users " +
            "<set>" +
            "<if test='nickname != null'>nickname = #{nickname},</if>" +
            "<if test='email != null'>email = #{email},</if>" +
            "<if test='phone != null'>phone = #{phone},</if>" +
            "<if test='avatar != null'>avatar = #{avatar},</if>" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    int update(User user);

    @Update("UPDATE users SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Select("SELECT COUNT(*) FROM users WHERE id = #{id}")
    int countById(Long id);

    @Select("SELECT COUNT(*) FROM game_records WHERE user_id = #{userId}")
    int countGameRecords(Long userId);

    @Select("SELECT COALESCE(MAX(score), 0) FROM game_records WHERE user_id = #{userId}")
    Integer getHighestScore(Long userId);

    @Select("SELECT COALESCE(AVG(accuracy), 0) FROM game_records WHERE user_id = #{userId}")
    Double getAverageAccuracy(Long userId);

    @Select("SELECT COUNT(*) + 1 FROM (" +
            "  SELECT user_id, MAX(score) as max_score " +
            "  FROM game_records " +
            "  GROUP BY user_id " +
            "  HAVING MAX(score) > COALESCE((SELECT MAX(score) FROM game_records WHERE user_id = #{userId}), 0)" +
            ") AS ranked_users")
    Integer getUserRank(Long userId);

    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM game_records WHERE user_id = #{userId}")
    int deleteGameRecordsByUserId(Long userId);

    @Delete("DELETE FROM leaderboard WHERE user_id = #{userId}")
    int deleteLeaderboardByUserId(Long userId);
}
