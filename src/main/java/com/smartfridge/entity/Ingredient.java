package com.smartfridge.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "ingredient")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String quantity;

    @Column(name = "buy_date")
    private LocalDate buyDate;

    @Column(name = "expire_days")
    private Integer expireDays;

    @Column(nullable = false)
    private Integer status = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Ingredient() {
    }

    public Ingredient(Long id, Long userId, String name, String quantity, 
                     LocalDate buyDate, Integer expireDays, Integer status, 
                     LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.quantity = quantity;
        this.buyDate = buyDate;
        this.expireDays = expireDays;
        this.status = status;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        calculateStatus();
    }

    @PreUpdate
    protected void onUpdate() {
        calculateStatus();
    }

    public void calculateStatus() {
        if (buyDate == null || expireDays == null) {
            status = 0;
            return;
        }
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), buyDate.plusDays(expireDays));
        if (daysLeft <= 0) {
            status = 2;
        } else if (daysLeft <= 3) {
            status = 1;
        } else {
            status = 0;
        }
    }

    public long getRemainingDays() {
        if (buyDate == null || expireDays == null) {
            return -1;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), buyDate.plusDays(expireDays));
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public LocalDate getBuyDate() {
        return buyDate;
    }

    public void setBuyDate(LocalDate buyDate) {
        this.buyDate = buyDate;
    }

    public Integer getExpireDays() {
        return expireDays;
    }

    public void setExpireDays(Integer expireDays) {
        this.expireDays = expireDays;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
