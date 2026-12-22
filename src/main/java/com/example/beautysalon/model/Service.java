package com.example.beautysalon.model;

import com.example.beautysalon.exception.InvalidDataException;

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
            throw new InvalidDataException(
                    "Название услуги обязательно"
            );
        }

        if (name.trim().length() > 50) {
            throw new InvalidDataException(
                    "Название услуги не должно превышать 50 символов"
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
            throw new InvalidDataException(
                    "Категория услуги обязательна"
            );
        }

        if (category.trim().length() > 30) {
            throw new InvalidDataException(
                    "Категория не должна превышать 30 символов"
            );
        }

        this.category = category.trim();
    }

    public void setDuration(Integer duration) {

        if (duration == null || duration <= 0) {
            throw new InvalidDataException(
                    "Длительность услуги должна быть положительной"
            );
        }

        this.duration = duration;
    }

    public void setPrice(BigDecimal price) {

        if (price == null) {
            throw new InvalidDataException(
                    "Стоимость услуги обязательна"
            );
        }

        if (price.signum() < 0) {
            throw new InvalidDataException(
                    "Стоимость услуги не может быть отрицательной"
            );
        }

        if (price.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new InvalidDataException(
                    "Стоимость услуги не должна превышать 99999999.99"
            );
        }

        if (price.stripTrailingZeros().scale() > 2) {
            throw new InvalidDataException(
                    "Стоимость должна содержать не более двух знаков после запятой"
            );
        }

        this.price = price;
    }
}