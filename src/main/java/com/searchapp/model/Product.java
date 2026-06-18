package com.searchapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    private String id;
    private String name;
    private String description;
    private String category;
    private Double price;
    private Double rating;
    private Integer stock;
    private List<String> tags;
    private String brand;
    private LocalDateTime createdAt;

    // Used for displaying highlighted search results (not stored in ES)
    private String highlightedName;
    private String highlightedDescription;
}
