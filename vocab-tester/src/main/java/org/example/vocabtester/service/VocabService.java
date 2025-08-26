package org.example.vocabtester.service;

import org.example.vocabtester.entity.Word;
import org.example.vocabtester.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VocabService {
    private final WordRepository wordRepository;

    @Autowired
    public VocabService(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

// 根据传入的count参数，从wordRepository中获取随机的公共单词，并返回一个Word类型的List
    public List<Word> getRandomCommonWords(int count) {
        return wordRepository.findRandomWords(true, count);
    }

    public List<Word> getRandomUncommonWords(int count) {
        return wordRepository.findRandomWords(false, count);
    }

    public List<Word> getRandomDifficultyWords2(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.2,count);}
    public List<Word> getRandomDifficultyWords4(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.4,count);}
    public List<Word> getRandomDifficultyWords5(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.5,count);}
    public List<Word> getRandomDifficultyWords6(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.6,count);}
    public List<Word> getRandomDifficultyWords7(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.7,count);}
    public List<Word> getRandomDifficultyWords8(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.8,count);}
    public List<Word> getRandomDifficultyWords9(int count) {return wordRepository.findRandomWordsByDifficultyLevel(0.9,count);}
    public int countDifficultyLevel02(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return wordRepository.countByIdInAndDifficultyLevel(ids);
    }

}