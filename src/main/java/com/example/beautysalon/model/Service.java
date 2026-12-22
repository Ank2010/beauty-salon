package com.example.beautysalon.model;

import java.math.BigDecimal;

public class Service {

    private String name;
    private String category;
    private String description;
    private Integer duration;
    private BigDecimal price;

    public Service(String name, String category,
                   String description, Integer duration,
                   BigDecimal price) {

        this.name = name;
        this.category = category;
        this.description = description;
        this.duration = duration;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDuration() {
        return duration;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Service{" +
                "name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                ", duration=" + duration +
                ", price=" + price +
                '}';
    }
}
