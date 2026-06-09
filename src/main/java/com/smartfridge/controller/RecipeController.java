package com.smartfridge.controller;

import com.smartfridge.dto.IngredientDTO;
import com.smartfridge.entity.Ingredient;
import com.smartfridge.entity.RecipeHistory;
import com.smartfridge.entity.User;
import com.smartfridge.service.AIService;
import com.smartfridge.service.IngredientService;
import com.smartfridge.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/recipe")
public class RecipeController {

    private final IngredientService ingredientService;
    private final AIService aiService;
    private final UserService userService;

    public RecipeController(IngredientService ingredientService, AIService aiService, UserService userService) {
        this.ingredientService = ingredientService;
        this.aiService = aiService;
        this.userService = userService;
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);
        return user != null ? user.getId() : null;
    }

    @GetMapping
    public String recipePage(Model model) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        List<IngredientDTO> ingredients = ingredientService.getIngredientsByUserId(userId);
        List<RecipeHistory> history = aiService.getRecipeHistory(userId);

        model.addAttribute("ingredients", ingredients);
        model.addAttribute("history", history);
        model.addAttribute("selectedRecipe", "");

        return "fridge/recipe";
    }

    @PostMapping("/recommend")
    public String recommend(@RequestParam("ingredientIds") List<Long> ingredientIds, Model model) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        List<String> ingredientNames = new ArrayList<>();
        for (Long id : ingredientIds) {
            Ingredient ingredient = ingredientService.findById(id);
            if (ingredient != null && ingredient.getUserId().equals(userId)) {
                String name = ingredient.getName();
                if (ingredient.getQuantity() != null && !ingredient.getQuantity().isEmpty()) {
                    name += " (" + ingredient.getQuantity() + ")";
                }
                ingredientNames.add(name);
            }
        }

        List<IngredientDTO> ingredients = ingredientService.getIngredientsByUserId(userId);
        List<RecipeHistory> history = aiService.getRecipeHistory(userId);

        model.addAttribute("ingredients", ingredients);
        model.addAttribute("history", history);

        if (ingredientNames.isEmpty()) {
            model.addAttribute("error", "请选择至少一种食材");
            model.addAttribute("selectedRecipe", "");
            return "fridge/recipe";
        }

        String recipe = aiService.recommendRecipe(ingredientNames, userId);
        model.addAttribute("selectedRecipe", recipe);

        return "fridge/recipe";
    }

    @GetMapping("/history/{id}")
    public String showHistory(@PathVariable("id") Long id, Model model) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        RecipeHistory historyItem = null;
        List<RecipeHistory> history = aiService.getRecipeHistory(userId);
        for (RecipeHistory h : history) {
            if (h.getId().equals(id) && h.getUserId().equals(userId)) {
                historyItem = h;
                break;
            }
        }

        List<IngredientDTO> ingredients = ingredientService.getIngredientsByUserId(userId);

        model.addAttribute("ingredients", ingredients);
        model.addAttribute("history", history);

        if (historyItem != null) {
            model.addAttribute("selectedRecipe", historyItem.getAiResponse());
        } else {
            model.addAttribute("error", "找不到该推荐记录");
            model.addAttribute("selectedRecipe", "");
        }

        return "fridge/recipe";
    }
}
