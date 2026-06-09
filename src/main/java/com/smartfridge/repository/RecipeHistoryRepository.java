package com.smartfridge.repository;

import com.smartfridge.entity.RecipeHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeHistoryRepository extends JpaRepository<RecipeHistory, Long> {
    List<RecipeHistory> findByUserIdOrderByCreateTimeDesc(Long userId);
}
