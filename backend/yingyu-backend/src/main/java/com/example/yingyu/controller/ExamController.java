package com.example.yingyu.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.ExamQuestion;
import com.example.yingyu.service.DeepSeekService;
import com.example.yingyu.service.ExamQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam")
public class ExamController {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private ExamQuestionService examQuestionService;

    // 你的 DeepSeek API Key (统一定义，方便管理)
    private static final String API_KEY = "sk-9ca6c1e26ce740dcbd3e01b3c39109b4";
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    /**
     * 1. 请求 AI 动态生成练习题 (GET请求，接收 topic)
     */
    @GetMapping("/generate")
    public Result<List<ExamQuestion>> generateQuestions(@RequestParam String topic) {
        try {
            // 1. 调用 DeepSeek 生成 5 道题
            JSONArray aiResult = deepSeekService.generateQuestions(topic, 5);
            List<ExamQuestion> questionList = new ArrayList<>();

            // 2. 将 JSON 转换为实体类
            for (int i = 0; i < aiResult.size(); i++) {
                JSONObject obj = aiResult.getJSONObject(i);
                ExamQuestion q = new ExamQuestion();
                q.setTopic(topic);
                q.setContent(obj.getStr("content"));
                q.setOptionA(obj.getStr("optionA"));
                q.setOptionB(obj.getStr("optionB"));
                q.setOptionC(obj.getStr("optionC"));
                q.setOptionD(obj.getStr("optionD"));
                q.setAnswer(obj.getStr("answer"));
                q.setAnalysis(obj.getStr("analysis"));
                questionList.add(q);
            }

            // 3. 批量保存到数据库 (不仅出题，还悄悄积累到我们的专属题库里)
            examQuestionService.saveBatch(questionList);

            // 4. 返回给小程序进行展示
            return Result.success(questionList);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("AI出题失败，请重试：" + e.getMessage());
        }
    }

    /**
     * 2. AI 私教自由对话接口 (POST请求，接收聊天信息)
     */
    @PostMapping("/chat")
    public Result<String> chatWithAI(@RequestBody Map<String, String> params) {
        String userMessage = params.get("message");
        try {
            // 1. 给 AI 下达“死命令”，严禁使用 Markdown
            String prompt = "你是一个专业、幽默、有耐心的英语私教。请回答学生的提问。\n" +
                    "【排版强制要求】：请只使用纯文本回复，绝对禁止使用任何 Markdown 语法（不要使用 #、* 等符号）。请多使用换行符来分段，保证在手机端阅读清晰舒服。\n\n" +
                    "学生提问：" + userMessage;

            cn.hutool.json.JSONObject requestBody = new cn.hutool.json.JSONObject();
            requestBody.set("model", "deepseek-chat");
            cn.hutool.json.JSONArray messages = new cn.hutool.json.JSONArray();
            cn.hutool.json.JSONObject message = new cn.hutool.json.JSONObject();
            message.set("role", "user");
            message.set("content", prompt);
            messages.add(message);

            requestBody.set("messages", messages);

            String result = cn.hutool.http.HttpRequest.post("https://api.deepseek.com/chat/completions")
                    .header("Authorization", "Bearer sk-9ca6c1e26ce740dcbd3e01b3c39109b4")
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(60000)
                    .execute().body();

            cn.hutool.json.JSONObject responseObj = cn.hutool.json.JSONUtil.parseObj(result);
            String aiReply = responseObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");

            // 2. 双重保险：在 Java 里强行把可能漏网的 Markdown 符号剔除掉
            aiReply = aiReply.replace("**", "")
                    .replace("###", "")
                    .replace("##", "")
                    .replace("#", "");

            return Result.success(aiReply);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("网络开小差了，请重新发送：" + e.getMessage());
        }
    }
}