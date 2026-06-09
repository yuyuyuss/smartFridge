package com.smartfridge.service;

import com.smartfridge.dto.IngredientDTO;
import com.smartfridge.entity.Ingredient;
import com.smartfridge.repository.IngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    public List<IngredientDTO> getIngredientsByUserId(Long userId) {
        List<Ingredient> ingredients = ingredientRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return ingredients.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public Ingredient findById(Long id) {
        return ingredientRepository.findById(id).orElse(null);
    }

    @Transactional
    public Ingredient save(Ingredient ingredient) {
        ingredient.calculateStatus();
        return ingredientRepository.save(ingredient);
    }

    @Transactional
    public void delete(Long id) {
        ingredientRepository.deleteById(id);
    }

    public long countByStatus(Long userId, Integer status) {
        return ingredientRepository.countByUserIdAndStatus(userId, status);
    }

    public long countAll(Long userId) {
        return ingredientRepository.countByUserId(userId);
    }

    @Transactional
    public void updateAllStatuses() {
        List<Ingredient> allIngredients = ingredientRepository.findAll();
        for (Ingredient ingredient : allIngredients) {
            ingredient.calculateStatus();
            ingredientRepository.save(ingredient);
        }
    }

    private IngredientDTO convertToDTO(Ingredient ingredient) {
        IngredientDTO dto = new IngredientDTO();
        dto.setId(ingredient.getId());
        dto.setName(ingredient.getName());
        dto.setQuantity(ingredient.getQuantity());
        dto.setBuyDate(ingredient.getBuyDate() != null ? ingredient.getBuyDate().toString() : null);
        dto.setExpireDays(ingredient.getExpireDays());
        dto.setStatus(ingredient.getStatus());
        dto.setRemainingDays(ingredient.getRemainingDays());
        return dto;
    }
}
