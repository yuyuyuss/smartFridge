package com.smartfridge.service;

import com.google.gson.Gson;
import com.smartfridge.entity.RecipeHistory;
import com.smartfridge.repository.RecipeHistoryRepository;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AIService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    private final RecipeHistoryRepository recipeHistoryRepository;
    private final Gson gson = new Gson();

    public AIService(RecipeHistoryRepository recipeHistoryRepository) {
        this.recipeHistoryRepository = recipeHistoryRepository;
    }

    public String recommendRecipe(List<String> ingredients, Long userId) {
        // 先尝试调用真实AI
        String aiResult = callAIService(ingredients);
        
        if (aiResult != null && aiResult.startsWith("抱歉") == false) {
            saveRecipeHistory(userId, String.join(", ", ingredients), aiResult);
            return aiResult;
        }
        
        // AI调用失败时返回预设菜谱
        String fallbackRecipe = generateFallbackRecipe(ingredients);
        saveRecipeHistory(userId, String.join(", ", ingredients), fallbackRecipe);
        return fallbackRecipe;
    }

    private String callAIService(List<String> ingredients) {
        try {
            String prompt = buildPrompt(ingredients);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "你是一位专业的中餐美食家，擅长根据用户提供的食材推荐合适的家常菜做法。\n\n" +
                    "请严格按照以下格式输出，使用标准Markdown语法：\n\n" +
                    "### 格式要求：\n" +
                    "# 菜名\n\n" +
                    "## 所需食材\n" +
                    "- 食材1（用量）\n" +
                    "- 食材2（用量）\n" +
                    "- ...\n\n" +
                    "## 制作步骤\n" +
                    "1. 第一步描述...\n" +
                    "2. 第二步描述...\n" +
                    "3. 第三步描述...\n" +
                    "...\n\n" +
                    "## 烹饪小贴士\n" +
                    "- 提示1：...\n" +
                    "- 提示2：...\n\n" +
                    "### 注意事项：\n" +
                    "1. 菜名要准确，不要带序号或符号\n" +
                    "2. 食材清单要列出所有需要的材料，注明用量\n" +
                    "3. 步骤要详细清晰，按顺序编号\n" +
                    "4. 小贴士用项目符号列出，提供实用技巧\n" +
                    "5. 语言要口语化，通俗易懂\n" +
                    "6. 不需要任何开场白或结束语，直接输出菜谱内容");
            messages.add(systemMessage);

            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);

            requestBody.put("messages", messages);

            String jsonBody = gson.toJson(requestBody);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .build();
            MediaType mediaType = MediaType.parse("application/json; charset=utf-8");

            RequestBody body = RequestBody.create(jsonBody, mediaType);
            Request request = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    System.err.println("AI API 调用失败: " + response.code());
                    System.err.println("响应: " + responseBody);
                    return null;
                }

                Map<String, Object> responseMap = gson.fromJson(responseBody, Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    String content = (String) message.get("content");
                    return content;
                }

                return null;

            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String generateFallbackRecipe(List<String> ingredients) {
        String ingredientText = String.join(", ", ingredients);
        
        StringBuilder recipe = new StringBuilder();
        recipe.append("# 家常小炒\n\n");
        recipe.append("## 所需食材\n");
        recipe.append("- 您提供的食材: ").append(ingredientText).append("\n");
        recipe.append("- 食用油适量\n");
        recipe.append("- 盐少许\n");
        recipe.append("- 生姜片3片\n\n");
        
        recipe.append("## 制作步骤\n");
        recipe.append("1. 将所有食材清洗干净，切好备用\n");
        recipe.append("2. 锅中倒入适量食用油，放入生姜片爆香\n");
        recipe.append("3. 先放入不易熟的食材翻炒2-3分钟\n");
        recipe.append("4. 再放入易熟的食材继续翻炒至熟\n");
        recipe.append("5. 根据个人口味加入适量盐调味，翻炒均匀即可出锅\n\n");
        
        recipe.append("## 烹饪小贴士\n");
        recipe.append("- 注意火候控制，不要炒焦\n");
        recipe.append("- 如果食材太干，可以适当加一点清水\n");
        recipe.append("- 可以根据喜好添加生抽、蒜末等调味品\n");
        
        return recipe.toString();
    }

    private String buildPrompt(List<String> ingredients) {
        StringBuilder sb = new StringBuilder();
        sb.append("我现在可以使用的食材有：\n");
        for (String ingredient : ingredients) {
            sb.append("- ").append(ingredient).append("\n");
        }
        sb.append("\n请帮我用这些食材设计一道美味的家常菜，尽量使用我提供的食材，");
        sb.append("如果需要额外的辅料也可以适当添加。请按要求的格式输出菜谱。");
        return sb.toString();
    }

    private void saveRecipeHistory(Long userId, String ingredientsUsed, String aiResponse) {
        try {
            RecipeHistory history = new RecipeHistory();
            history.setUserId(userId);
            history.setIngredientsUsed(ingredientsUsed);
            history.setAiResponse(aiResponse);
            history.setCreateTime(LocalDateTime.now());
            recipeHistoryRepository.save(history);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<RecipeHistory> getRecipeHistory(Long userId) {
        return recipeHistoryRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
}
