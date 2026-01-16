package com.it.luobotou.mapper;

import com.it.luobotou.entity.GameRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface GameRecordMapper {

    @Insert("INSERT INTO game_records(user_id, score, hit_count, miss_count, accuracy, duration, difficulty, game_mode, started_at, ended_at) " +
            "VALUES(#{userId}, #{score}, #{hitCount}, #{missCount}, #{accuracy}, #{duration}, #{difficulty}, #{gameMode}, #{startedAt}, #{endedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(GameRecord gameRecord);

    @Select("SELECT * FROM game_records WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<GameRecord> findByUserId(@Param("userId") Long userId, @Param("limit") int limit, @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM game_records WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    @Select("SELECT * FROM game_records WHERE id = #{id}")
    GameRecord findById(Long id);

    @Select("SELECT * FROM game_records ORDER BY score DESC LIMIT 1")
    GameRecord findHighestScore();
}
