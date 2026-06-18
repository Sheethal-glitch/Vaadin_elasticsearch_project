package com.searchapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {
    private List<Product> products;
    private long totalHits;
    private int currentPage;
    private int pageSize;
    private int totalPages;
}
