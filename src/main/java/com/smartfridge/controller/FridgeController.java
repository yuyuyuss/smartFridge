package com.smartfridge.controller;

import com.smartfridge.dto.IngredientDTO;
import com.smartfridge.entity.Ingredient;
import com.smartfridge.entity.User;
import com.smartfridge.service.IngredientService;
import com.smartfridge.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/fridge")
public class FridgeController {

    private final IngredientService ingredientService;
    private final UserService userService;

    public FridgeController(IngredientService ingredientService, UserService userService) {
        this.ingredientService = ingredientService;
        this.userService = userService;
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);
        return user != null ? user.getId() : null;
    }

    @GetMapping
    public String fridge(Model model) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        List<IngredientDTO> ingredients = ingredientService.getIngredientsByUserId(userId);
        long totalCount = ingredientService.countAll(userId);
        long expiringCount = ingredientService.countByStatus(userId, 1);
        long expiredCount = ingredientService.countByStatus(userId, 2);

        model.addAttribute("ingredients", ingredients);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("expiringCount", expiringCount);
        model.addAttribute("expiredCount", expiredCount);

        return "fridge/index";
    }

    @GetMapping("/add")
    public String addPage() {
        return "fridge/add";
    }

    @PostMapping("/add")
    public String addIngredient(@RequestParam String name,
                               @RequestParam(required = false) String quantity,
                               @RequestParam String buyDate,
                               @RequestParam Integer expireDays,
                               RedirectAttributes redirectAttributes) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setUserId(userId);
        ingredient.setName(name);
        ingredient.setQuantity(quantity);
        ingredient.setBuyDate(LocalDate.parse(buyDate));
        ingredient.setExpireDays(expireDays);
        ingredient.setStatus(0);

        ingredientService.save(ingredient);
        redirectAttributes.addFlashAttribute("success", "食材添加成功");

        return "redirect:/fridge";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient == null || !ingredient.getUserId().equals(userId)) {
            return "redirect:/fridge";
        }

        model.addAttribute("ingredient", ingredient);
        return "fridge/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateIngredient(@PathVariable Long id,
                                   @RequestParam String name,
                                   @RequestParam(required = false) String quantity,
                                   @RequestParam String buyDate,
                                   @RequestParam Integer expireDays,
                                   RedirectAttributes redirectAttributes) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient == null || !ingredient.getUserId().equals(userId)) {
            return "redirect:/fridge";
        }

        ingredient.setName(name);
        ingredient.setQuantity(quantity);
        ingredient.setBuyDate(LocalDate.parse(buyDate));
        ingredient.setExpireDays(expireDays);

        ingredientService.save(ingredient);
        redirectAttributes.addFlashAttribute("success", "食材更新成功");

        return "redirect:/fridge";
    }

    @GetMapping("/delete/{id}")
    public String deleteIngredient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return "redirect:/login";
        }

        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient != null && ingredient.getUserId().equals(userId)) {
            ingredientService.delete(id);
            redirectAttributes.addFlashAttribute("success", "食材删除成功");
        }

        return "redirect:/fridge";
    }
}
