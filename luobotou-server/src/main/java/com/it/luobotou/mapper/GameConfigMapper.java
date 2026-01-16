package com.it.luobotou.mapper;

import com.it.luobotou.entity.GameConfig;
import org.apache.ibatis.annotations.*;

@Mapper
public interface GameConfigMapper {

    @Insert("INSERT INTO game_config(user_id, difficulty, mole_duration, mole_interval, game_duration, hitsound_enabled, bgm_enabled) " +
            "VALUES(#{userId}, #{difficulty}, #{moleDuration}, #{moleInterval}, #{gameDuration}, #{hitsoundEnabled}, #{bgmEnabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(GameConfig gameConfig);

    @Select("SELECT * FROM game_config WHERE user_id = #{userId}")
    GameConfig findByUserId(Long userId);

    @Select("SELECT * FROM game_config WHERE user_id IS NULL AND difficulty = #{difficulty}")
    GameConfig findDefaultByDifficulty(Integer difficulty);

    @Update("UPDATE game_config SET difficulty = #{difficulty}, mole_duration = #{moleDuration}, " +
            "mole_interval = #{moleInterval}, game_duration = #{gameDuration}, hitsound_enabled = #{hitsoundEnabled}, bgm_enabled = #{bgmEnabled} " +
            "WHERE user_id = #{userId}")
    int updateByUserId(GameConfig gameConfig);

    @Delete("DELETE FROM game_config WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
