package com.smartfridge.util;

import com.smartfridge.service.IngredientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasks.class);
    private final IngredientService ingredientService;

    public ScheduledTasks(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void updateIngredientStatuses() {
        logger.info("开始执行食材状态更新任务...");
        try {
            ingredientService.updateAllStatuses();
            logger.info("食材状态更新任务完成");
        } catch (Exception e) {
            logger.error("食材状态更新任务失败: {}", e.getMessage());
        }
    }
}
