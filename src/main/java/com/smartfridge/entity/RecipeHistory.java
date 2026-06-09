package com.smartfridge.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recipe_history")
public class RecipeHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ingredients_used", length = 500)
    private String ingredientsUsed;

    @Column(name = "ai_response", columnDefinition = "TEXT")
    private String aiResponse;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    public RecipeHistory() {
    }

    public RecipeHistory(Long id, Long userId, String ingredientsUsed, 
                        String aiResponse, LocalDateTime createTime) {
        this.id = id;
        this.userId = userId;
        this.ingredientsUsed = ingredientsUsed;
        this.aiResponse = aiResponse;
        this.createTime = createTime;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getIngredientsUsed() {
        return ingredientsUsed;
    }

    public void setIngredientsUsed(String ingredientsUsed) {
        this.ingredientsUsed = ingredientsUsed;
    }

    public String getAiResponse() {
        return aiResponse;
    }

    public void setAiResponse(String aiResponse) {
        this.aiResponse = aiResponse;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
