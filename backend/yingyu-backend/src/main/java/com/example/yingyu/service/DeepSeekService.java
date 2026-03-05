package com.example.yingyu.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.yingyu.entity.ListeningMaterial;
import com.example.yingyu.entity.ReadingArticle;
import org.springframework.stereotype.Service;

@Service
public class DeepSeekService {

    private static final String API_KEY = "sk-9ca6c1e26ce740dcbd3e01b3c39109b4";
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    /**
     * 1. 刷题模块：生成单项选择题
     */
    public JSONArray generateQuestions(String topic, int count) {
        String prompt = "你是一个专业的英语教师。请为我生成" + count + "道单项选择题，考查的主题是：【" + topic + "】。\n" +
                "请严格只返回一个合法的JSON数组，不要包含任何Markdown标记。格式如下：\n" +
                "[\n  {\"content\": \"题目\", \"optionA\": \"A\", \"optionB\": \"B\", \"optionC\": \"C\", \"optionD\": \"D\", \"answer\": \"A\", \"analysis\": \"解析\"}\n]";

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "deepseek-chat");
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.set("role", "user");
        message.set("content", prompt);
        messages.add(message);
        requestBody.set("messages", messages);
        requestBody.set("temperature", 0.3);

        try {
            String result = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(60000)
                    .execute().body();

            JSONObject responseObj = JSONUtil.parseObj(result);
            String aiContent = responseObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");
            aiContent = aiContent.replace("```json", "").replace("```", "").trim();
            return JSONUtil.parseArray(aiContent);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("生成题目失败：" + e.getMessage());
        }
    }

    /**
     * 2. 阅读模块：生成双语阅读文章 (带严格分级)
     */
    public ReadingArticle generateReadingArticle(String category, String topic) {
        String levelRequirement = "";
        switch (category) {
            case "初中": levelRequirement = "字数100-120词。初中大纲词汇，简单句为主。"; break;
            case "高中": levelRequirement = "字数200-250词。高中大纲词汇，包含从句。"; break;
            case "四级": levelRequirement = "字数300-350词。四级大纲词汇，长难句较多。"; break;
            case "六级": levelRequirement = "字数450-500词。六级高级词汇，结构复杂。"; break;
            case "考研": levelRequirement = "字数500-600词。考研词汇，极具挑战性的长难句，思辨性强。"; break;
            case "雅思":
            case "托福": levelRequirement = "字数500-700词。母语者学术英语表达。"; break;
            default: levelRequirement = "字数300词左右。"; break;
        }

        String prompt = "你是一个顶级的英语教研专家。请为【" + category + "】级别的学生写一篇关于【" + topic + "】的英语短文。\n【难度限制】：" + levelRequirement + "\n" +
                "【格式要求】：请只返回合法的JSON对象，绝对禁止Markdown。格式如下：\n" +
                "{\n  \"summary\": \"核心考点摘要(50字内)\",\n  \"fullTextEn\": \"完整的英文全文(换行分段)\",\n  \"fullTextZh\": \"完整的中文全文(换行分段)\",\n" +
                "  \"paragraphs\": [\n    {\"en\": \"精选段落1英文\", \"zh\": \"精选段落1中文\"}\n  ]\n}";

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "deepseek-chat");
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.set("role", "user");
        message.set("content", prompt);
        messages.add(message);
        requestBody.set("messages", messages);
        requestBody.set("temperature", 0.5);

        try {
            String result = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(60000)
                    .execute().body();

            JSONObject responseObj = JSONUtil.parseObj(result);
            String aiContent = responseObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");
            aiContent = aiContent.replace("```json", "").replace("```", "").trim();

            JSONObject articleJson = JSONUtil.parseObj(aiContent);
            ReadingArticle article = new ReadingArticle();
            article.setSummary(articleJson.getStr("summary"));

            JSONObject contentObj = new JSONObject();
            contentObj.set("fullTextEn", articleJson.getStr("fullTextEn"));
            contentObj.set("fullTextZh", articleJson.getStr("fullTextZh"));
            contentObj.set("paragraphs", articleJson.getJSONArray("paragraphs"));

            article.setContentJson(contentObj.toString());
            return article;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI生成文章失败：" + e.getMessage());
        }
    }

    /**
     * 3. 听力模块：生成听力原文与选择题 (音频交由小程序端切片播放)
     */
    public ListeningMaterial generateListeningMaterial(String category, String topic) {
        String prompt = "你是一个英语听力教研专家。请为【" + category + "】级别的学生生成一段英语听力对话或独白，主题是【" + topic + "】，并基于此出一段单项选择题。\n" +
                "【格式要求】：请只返回合法的JSON对象，绝对禁止Markdown。格式严格如下：\n" +
                "{\n" +
                "  \"scriptEn\": \"听力原文（英文，100-200字左右）\",\n" +
                "  \"scriptZh\": \"听力原文的中文精准翻译\",\n" +
                "  \"question\": \"根据听力原文提出的问题（英文）\",\n" +
                "  \"optionA\": \"选项A（英文）\",\n" +
                "  \"optionB\": \"选项B（英文）\",\n" +
                "  \"optionC\": \"选项C（英文）\",\n" +
                "  \"optionD\": \"选项D（英文）\",\n" +
                "  \"answer\": \"正确答案（A/B/C/D）\",\n" +
                "  \"analysis\": \"中文解析（为什么选这个）\"\n" +
                "}";

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "deepseek-chat");
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.set("role", "user");
        message.set("content", prompt);
        messages.add(message);
        requestBody.set("messages", messages);
        requestBody.set("temperature", 0.4);

        try {
            String result = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(60000)
                    .execute().body();

            JSONObject responseObj = JSONUtil.parseObj(result);
            String aiContent = responseObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getStr("content");
            aiContent = aiContent.replace("```json", "").replace("```", "").trim();

            JSONObject listenJson = JSONUtil.parseObj(aiContent);
            ListeningMaterial material = new ListeningMaterial();

            // 音频留空，交由小程序前端动态切片发音！
            // 给管理端生成一个简短的试听音频（包含开场白和问题），绝对不会超长报错
            String previewText = "Please listen to the material and answer the question. " + listenJson.getStr("question");
            String encodedScript = java.net.URLEncoder.encode(previewText, "UTF-8");
            material.setAudioUrl("https://dict.youdao.com/dictvoice?audio=" + encodedScript + "&type=2");
            material.setCoverImg("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80");
            material.setSubtitlesJson(listenJson.toString());

            return material;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI生成听力失败：" + e.getMessage());
        }
    }
}