package com.example.yingyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.yingyu.entity.Word;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WordMapper extends BaseMapper<Word> {

    // ====== 新增：根据 userId 连表查询该用户学过的单词 ======
    @Select("SELECT w.* FROM word w INNER JOIN user_word_progress uwp ON w.id = uwp.word_id WHERE uwp.user_id = #{userId}")
    List<Word> getLearnedWordsByUserId(@Param("userId") Long userId);
}