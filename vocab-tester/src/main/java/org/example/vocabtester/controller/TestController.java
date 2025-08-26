package org.example.vocabtester.controller;

import org.example.vocabtester.entity.TestResult;
import org.example.vocabtester.entity.Word;
import org.example.vocabtester.service.Wordestimate;
import org.example.vocabtester.service.VocabService;
import org.example.vocabtester.repository.TestResultRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@SessionAttributes({"commonWords", "uncommonWords", "commonKnownIds", "uncommonKnownIds"})
public class TestController {

    private final VocabService vocabService;
    private final TestResultRepository testResultRepository;
    private Wordestimate wordestimate;
// 自动注入VocabService、EstimationService和TestResultRepository
    @Autowired
    public TestController(VocabService vocabService,
                          TestResultRepository testResultRepository,Wordestimate wordestimate) {
        // 将注入的VocabService赋值给成员变量
        this.vocabService = vocabService;
        // 将注入的TestResultRepository赋值给成员变量
        this.testResultRepository = testResultRepository;
        this.wordestimate = wordestimate;
    }

    @GetMapping("/") // 当访问根路径时，执行该方法
    public String home() {
        return "index"; // 返回index页面
    }


    @GetMapping("/test/common")
    // 处理GET请求，路径为/test/common
    public String commonTest(Model model) {
        List<Word> commonWords = new ArrayList<>();
        commonWords.addAll(vocabService.getRandomDifficultyWords2(25));
        commonWords.addAll(vocabService.getRandomDifficultyWords4(25));
        // 将获取的常用单词添加到model中
        model.addAttribute("commonWords", commonWords);
        // 将一个空的ArrayList<Long>添加到model中
        model.addAttribute("commonKnownIds", new ArrayList<Long>());
        // 返回common-test页面
        return "common-test";
    }

    @PostMapping("/test/common")
    // 处理POST请求，路径为/test/common
    public String submitCommonTest(
            @RequestParam(value = "knownIds", required = false) List<Long> knownIds,
            // 从请求参数中获取knownIds，如果不存在则为null
            @ModelAttribute("commonKnownIds") List<Long> commonKnownIds) {

            // 从模型中获取commonKnownIds
        if (knownIds != null) {
            // 如果knownIds不为null
            commonKnownIds.clear();
            // 清空commonKnownIds
            commonKnownIds.addAll(knownIds);
            // 将knownIds添加到commonKnownIds中
        }
        return "redirect:/test/uncommon";
        // 重定向到/test/uncommon
    }


   @GetMapping("/test/uncommon")
   public String uncommonTest(
           Model model,
           @ModelAttribute("commonKnownIds") List<Long> commonKnownIds) { // 添加这个参数获取常用词已知ID

       // 根据commonKnownIds的大小动态计算不常见单词的数量
       int commonKnownCount = commonKnownIds.size();
       int uncommonWordCount;
       // 统计难度为0.2的已知单词数量
       int difficulty02Count = vocabService.countDifficultyLevel02(commonKnownIds);
       List<Word> uncommonWords = new ArrayList<>();


       if (commonKnownCount <= 10) {
           if (difficulty02Count > commonKnownCount*0.5)
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords2(15));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(7));
           } else if (difficulty02Count == commonKnownCount*0.5) {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords2(11));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(11));
           }else
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(15));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords2(7));
           }
       } else if (commonKnownCount>10&&commonKnownCount <=25) {
           if (difficulty02Count > commonKnownCount*0.5)
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(20));
           } else if (difficulty02Count == commonKnownCount*0.5) {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(25));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(25));
           }else
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(20));
           }
       } else if(commonKnownCount>25&&commonKnownCount <=40){
           if (difficulty02Count > commonKnownCount*0.75)
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(20));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(35));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(15));
           } else if (difficulty02Count <= commonKnownCount*0.75&&difficulty02Count >commonKnownCount*0.5) {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords4(10));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(35));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(20));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords7(5));
           }else if(difficulty02Count == commonKnownCount*0.5)
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords7(10));
           }else
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(20));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(25));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords7(15));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords8(10));
           }
       }else{
           if(commonKnownCount<45)
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(10));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords7(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords8(20));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords9(10));
           }
           else
           {
               uncommonWords.addAll(vocabService.getRandomDifficultyWords5(5));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords6(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords7(30));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords8(20));
               uncommonWords.addAll(vocabService.getRandomDifficultyWords9(15));

           }
       }

       //
       // List<Word> uncommonWords = vocabService.getRandomUncommonWords(uncommonWordCount);

       // 将结果添加到model中
       model.addAttribute("uncommonWords", uncommonWords);
       model.addAttribute("uncommonKnownIds", new ArrayList<Long>());

       return "uncommon-test";
   }

    @PostMapping("/test/uncommon")
    public String submitUncommonTest(
            // 请求参数，可选，用于存储已知的ID列表
            @RequestParam(value = "knownIds", required = false) List<Long> knownIds,
            // 模型属性，用于存储已知的ID列表
            @ModelAttribute("commonKnownIds") List<Long> commonKnownIds,
            // 模型属性，用于存储未知的ID列表
            @ModelAttribute("uncommonKnownIds") List<Long> uncommonKnownIds,
            // 模型属性，用于存储所有测试单词
            @ModelAttribute("commonWords") List<Word> commonWords,
            @ModelAttribute("uncommonWords") List<Word> uncommonWords,
            // 会话对象
            HttpSession session) {

        // 如果已知ID列表不为空，则将未知ID列表清空，并将已知ID列表添加到未知ID列表中
        if (knownIds != null) {
            uncommonKnownIds.clear();
            uncommonKnownIds.addAll(knownIds);
        }

        // 获取已知ID列表的大小
        int commonKnown = commonKnownIds.size();
        // 获取未知ID列表的大小
        int uncommonKnown = uncommonKnownIds.size();

       long vocabularySize = wordestimate.advancedEstimate(commonKnownIds, uncommonKnownIds);

        // 创建TestResult对象，并设置会话ID、已知ID列表大小、未知ID列表大小和估计的词汇表大小
        TestResult result = new TestResult();
        result.setSessionId(session.getId());
        result.setCommonKnown(commonKnown);
        result.setUncommonKnown(uncommonKnown);
        result.setEstimatedVocabulary(vocabularySize);

        // 将TestResult对象保存到testResultRepository中
        testResultRepository.save(result);

        // 重定向到结果页面，并传递估计的词汇表大小作为参数
        return "redirect:/result?vocabulary=" + vocabularySize;
    }



}