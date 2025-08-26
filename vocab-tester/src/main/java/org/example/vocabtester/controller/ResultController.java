package org.example.vocabtester.controller;

/*import org.example.vocabtester.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;*/
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ResultController {

    /*private final ValidationService validationService;

    @Autowired
    public ResultController(ValidationService validationService) {
        this.validationService = validationService;
    }*/

    @GetMapping("/result")
    public String showResult(@RequestParam("vocabulary") long vocabulary, Model model) {
        model.addAttribute("vocabulary", vocabulary);

        // 添加水平评估
        String level = "基础水平 (Beginner)";
        String suggestion = "重点学习高频词汇，掌握日常交流用语";

        if (vocabulary >= 3000 && vocabulary < 6000) {
            level = "中级水平 (Intermediate)";
            suggestion = "扩展专业领域词汇，提高阅读理解能力";
        } else if (vocabulary >= 6000 && vocabulary < 10000) {
            level = "中高级水平 (Upper-Intermediate)";
            suggestion = "加强学术词汇积累，提升写作表达能力";
        } else if (vocabulary >= 10000 && vocabulary < 20000) {
            level = "高级水平 (Advanced)";
            suggestion = "关注专业术语和习惯用语，达到母语水平";
        } else if (vocabulary >= 20000) {
            level = "专业水平 (Professional)";
            suggestion = "继续扩展专业词汇，保持语言敏感性";
        }

        model.addAttribute("level", level);
        model.addAttribute("suggestion", suggestion);

        return "result";
    }

   /* @GetMapping("/validation")
    // 处理GET请求，路径为/validation
    public String showValidation(Model model) {
        // 调用ValidationService的compareWithExternalService方法，获取验证结果
        ValidationService.ValidationResult result = validationService.compareWithExternalService();
        // 将验证结果添加到model中
        model.addAttribute("validationResult", result);
        // 返回"validation"视图
        return "validation";
    }*/
}