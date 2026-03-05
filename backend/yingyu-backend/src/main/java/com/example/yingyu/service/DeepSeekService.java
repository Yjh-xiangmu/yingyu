package com.example.yingyu.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Service;

@Service
public class DeepSeekService {

    // 你的 DeepSeek API Key
    private static final String API_KEY = "sk-9ca6c1e26ce740dcbd3e01b3c39109b4";
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    /**
     * 调用 DeepSeek 生成题目
     * @param topic 题目主题（比如：四级语法、考研词汇）
     * @param count 生成数量
     * @return 返回解析好的 JSON 数组
     */
    public JSONArray generateQuestions(String topic, int count) {
        // 1. 精心设计的 Prompt（提示词），强制要求 AI 返回纯 JSON 格式
        String prompt = "你是一个专业的英语教师。请为我生成" + count + "道单项选择题，考查的主题是：【" + topic + "】。\n" +
                "请严格只返回一个合法的JSON数组，不要包含任何Markdown标记（如```json），也不要包含任何多余的解释文字。格式如下：\n" +
                "[\n" +
                "  {\n" +
                "    \"content\": \"题目内容\",\n" +
                "    \"optionA\": \"A选项\",\n" +
                "    \"optionB\": \"B选项\",\n" +
                "    \"optionC\": \"C选项\",\n" +
                "    \"optionD\": \"D选项\",\n" +
                "    \"answer\": \"A\",\n" +
                "    \"analysis\": \"详细的中文解析\"\n" +
                "  }\n" +
                "]";

        // 2. 构造请求参数
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "deepseek-chat"); // 使用 V3 模型，便宜且速度快

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.set("role", "user");
        message.set("content", prompt);
        messages.add(message);
        requestBody.set("messages", messages);
        // 降低 temperature 可以让 AI 的输出格式更稳定
        requestBody.set("temperature", 0.3);

        // 3. 发送 HTTP 请求
        try {
            String result = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(60000) // 改成 60000 (60秒)，或者 120000 (120秒)
                    .execute().body();

            // 4. 解析返回值
            JSONObject responseObj = JSONUtil.parseObj(result);
            String aiContent = responseObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");

            // 清理可能存在的 markdown 标记 (容错处理)
            aiContent = aiContent.replace("```json", "").replace("```", "").trim();

            return JSONUtil.parseArray(aiContent);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("调用 DeepSeek 生成题目失败：" + e.getMessage());
        }
    }
}