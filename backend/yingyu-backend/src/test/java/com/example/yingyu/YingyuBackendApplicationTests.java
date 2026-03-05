package com.example.yingyu;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.yingyu.entity.Word;
import com.example.yingyu.service.WordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class YingyuBackendApplicationTests {

    @Autowired
    private WordService wordService;

    @Test
    void importWordsFromJson() {
        String jsonFolderPath = "E:\\Projects\\yingyu\\json";
        File folder = new File(jsonFolderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("找不到指定的文件夹，请检查路径：" + jsonFolderPath);
            return;
        }

        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("文件夹中没有 json 文件！");
            return;
        }

        System.out.println("开始导入单词数据...");

        for (File file : files) {
            String fileName = file.getName();
            String category = fileName.replace(".json", "");
            System.out.println("正在处理分类：" + category);

            String jsonStr = FileUtil.readString(file, StandardCharsets.UTF_8);

            try {
                JSONArray jsonArray = JSONUtil.parseArray(jsonStr);
                List<Word> wordList = new ArrayList<>();

                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject jsonObj = jsonArray.getJSONObject(i);

                    Word word = new Word();

                    // 1. 获取单词名 (真实字段名是 "word")
                    String wordName = jsonObj.getStr("word");
                    if (wordName == null || wordName.trim().isEmpty()) {
                        continue; // 防止空单词引发数据库报错
                    }
                    word.setWordName(wordName);

                    // 2. 目前这版 JSON 没有音标字段，暂时留空
                    word.setPhoneticUs("");
                    word.setPhoneticUk("");

                    // 3. 解析翻译 (真实字段名是 "translations")
                    JSONArray transArray = jsonObj.getJSONArray("translations");
                    StringBuilder transBuilder = new StringBuilder();
                    if (transArray != null) {
                        for (int j = 0; j < transArray.size(); j++) {
                            JSONObject transObj = transArray.getJSONObject(j);
                            String type = transObj.getStr("type");               // 词性，如 "n"
                            String translation = transObj.getStr("translation"); // 翻译，如 "能力"

                            if (type != null && !type.isEmpty()) {
                                transBuilder.append(type).append(". ");
                            }
                            if (translation != null) {
                                transBuilder.append(translation).append("; ");
                            }
                        }
                    }
                    word.setTranslation(transBuilder.toString().trim());
                    word.setCategory(category);

                    wordList.add(word);

                    if (wordList.size() >= 1000) {
                        wordService.saveBatch(wordList);
                        wordList.clear();
                    }
                }

                if (!wordList.isEmpty()) {
                    wordService.saveBatch(wordList);
                }

                System.out.println("文件 " + fileName + " 导入完成！");

            } catch (Exception e) {
                System.err.println("解析文件 " + fileName + " 时出错：" + e.getMessage());
            }
        }

        System.out.println("所有单词数据导入完毕！");
    }
}