
package com.example.beautysalon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "services")
public class Service {

    @Id
    @Column(name = "service_name", length = 50)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "category", nullable = false, length = 30)
    private String category;

    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "price", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal price;

    protected Service() {
        // Конструктор для JPA
    }

    public Service(String name, String category,
                   String description, Integer duration,
                   BigDecimal price) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название услуги обязательно"
            );
        }

        this.name = name.trim();
        setCategory(category);
        setDescription(description);
        setDuration(duration);
        setPrice(price);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Integer getDuration() {
        return duration;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Категория услуги обязательна"
            );
        }
        this.category = category.trim();
    }

    public void setDuration(Integer duration) {
        if (duration == null || duration <= 0) {
            throw new IllegalArgumentException(
                    "Длительность должна быть положительной"
            );
        }
        this.duration = duration;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException(
                    "Стоимость не может быть отрицательной"
            );
        }
        this.price = price;
    }
}
