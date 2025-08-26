package org.example.vocabtester.controller;

import org.example.vocabtester.service.Actualestimate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DocumentEstimationController {

    private final Actualestimate documentEstimationService;

    @Autowired
    public DocumentEstimationController(Actualestimate documentEstimationService) {
        this.documentEstimationService = documentEstimationService;
    }

    @GetMapping("/estimate-vocabulary-from-document")
    public String estimateVocabularyFromDocument(@RequestParam String fileName) {
        documentEstimationService.estimateVocabularyFromDocument(fileName);
        return "Estimation process completed. Check the console for results.";
    }
}
/*
txt 文件存放在项目的 org/example/vocabtester/data 目录下
发送一个 GET 请求到
/estimate-vocabulary-from-document?fileName=yourFileName.txt，
其中 fileName 是你要读取的 txt 文件的名称
 */
