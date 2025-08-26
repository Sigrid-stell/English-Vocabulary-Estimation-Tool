package org.example.vocabtester.repository;

import org.example.vocabtester.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {

    // 根据isCommon字段和count参数查询随机Word列表
    @Query(value = "SELECT * FROM word WHERE is_common = ?1 ORDER BY RAND() LIMIT ?2", nativeQuery = true)
    List<Word> findRandomWords(boolean isCommon, int count);
    // 根据difficultyLevel字段和count参数查询随机Word列表
    @Query(value = "SELECT * FROM word WHERE difficulty_level = ?1 ORDER BY RAND() LIMIT ?2", nativeQuery = true)
    List<Word> findRandomWordsByDifficultyLevel(double difficultyLevel, int count);
    // 统计指定ID列表中难度为0.2的单词数量
    @Query("SELECT COUNT(w) FROM Word w WHERE w.id IN :ids AND w.difficultyLevel = 0.2")
    int countByIdInAndDifficultyLevel(@Param("ids") List<Long> ids);

    List<Word> findByDifficultyLevelBetween(double v, double v1);

    List<Word> findByWord(String trim);
}

