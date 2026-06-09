package com.smartfridge.repository;

import com.smartfridge.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    List<Ingredient> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT COUNT(i) FROM Ingredient i WHERE i.userId = :userId AND i.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Query("SELECT COUNT(i) FROM Ingredient i WHERE i.userId = :userId")
    long countByUserId(@Param("userId") Long userId);
}
