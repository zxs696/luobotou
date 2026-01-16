package com.it.luobotou.mapper;

import com.it.luobotou.entity.Leaderboard;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LeaderboardMapper {

    @Insert("INSERT INTO leaderboard(user_id, nickname, avatar, score, hit_count, difficulty, game_date) " +
            "VALUES(#{userId}, #{nickname}, #{avatar}, #{score}, #{hitCount}, #{difficulty}, #{gameDate}) " +
            "ON DUPLICATE KEY UPDATE " +
            "score = GREATEST(score, VALUES(score)), " +
            "hit_count = IF(score < VALUES(score), VALUES(hit_count), hit_count), " +
            "game_date = IF(score < VALUES(score), VALUES(game_date), game_date), " +
            "updated_at = CURRENT_TIMESTAMP")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrUpdate(Leaderboard leaderboard);

    @Select("SELECT * FROM leaderboard WHERE difficulty = #{difficulty} ORDER BY score DESC LIMIT #{limit}")
    List<Leaderboard> findByDifficulty(@Param("difficulty") Integer difficulty, @Param("limit") int limit);

    @Select("SELECT * FROM leaderboard WHERE user_id = #{userId} ORDER BY difficulty")
    List<Leaderboard> findByUserId(Long userId);

    @Select("SELECT * FROM leaderboard WHERE user_id = #{userId} AND difficulty = #{difficulty}")
    Leaderboard findByUserIdAndDifficulty(@Param("userId") Long userId, @Param("difficulty") Integer difficulty);

    @Select("SELECT COUNT(*) + 1 FROM leaderboard WHERE difficulty = #{difficulty} AND score > (SELECT score FROM leaderboard WHERE user_id = #{userId} AND difficulty = #{difficulty})")
    Integer getUserRank(@Param("userId") Long userId, @Param("difficulty") Integer difficulty);
}
