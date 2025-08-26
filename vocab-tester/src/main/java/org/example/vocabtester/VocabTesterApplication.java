package org.example.vocabtester;

import org.example.vocabtester.repository.WordRepository;
import org.example.vocabtester.service.Wordestimate;
import org.example.vocabtester.test.test;
import org.example.vocabtester.test.test1;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class VocabTesterApplication {
    public static void main(String[] args) {
        SpringApplication.run(VocabTesterApplication.class, args);
    }
/*@Bean
public CommandLineRunner commandLineRunner(WordRepository wordRepository, Wordestimate wordestimate) {
    return args -> {
        test testInstance = new test(wordRepository, wordestimate);
         testInstance.processVocabularyData();
    };
}*/
/*
    @Bean
    public CommandLineRunner commandLineRunner(WordRepository wordRepository, Wordestimate wordestimate) {
        return args -> {
            // 只在没有命令行参数时运行测试
            if (args.length == 0) {
                test1 testInstance = new test1(wordRepository, wordestimate);
                testInstance.processVocabularyData();
            }
        };
    }
*/
}