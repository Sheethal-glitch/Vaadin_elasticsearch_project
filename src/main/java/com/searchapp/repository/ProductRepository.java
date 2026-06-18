package com.searchapp.repository;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.IndexOperation;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.json.JsonData;
import com.searchapp.model.Product;
import com.searchapp.model.SearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ProductRepository {

    private final ElasticsearchClient client;

    @Value("${elasticsearch.index:products}")
    private String indexName;

    // ─── INDEX SETUP ──────────────────────────────────────────────────────────

    public void createIndexIfNotExists() throws IOException {
        boolean exists = client.indices()
                .exists(ExistsRequest.of(e -> e.index(indexName)))
                .value();

        if (!exists) {
            client.indices().create(CreateIndexRequest.of(c -> c
                    .index(indexName)
                    .mappings(m -> m
                            .properties("name",        p -> p.text(t -> t.analyzer("standard")))
                            .properties("description", p -> p.text(t -> t.analyzer("standard")))
                            .properties("category",    p -> p.keyword(k -> k))
                            .properties("brand",       p -> p.keyword(k -> k))
                            .properties("price",       p -> p.double_(d -> d))
                            .properties("rating",      p -> p.float_(f -> f))
                            .properties("stock",       p -> p.integer(i -> i))
                            .properties("tags",        p -> p.keyword(k -> k))
                            .properties("createdAt",   p -> p.date(d -> d))
                    )
            ));
            log.info("Created index: {}", indexName);
        }
    }

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public Product save(Product product) throws IOException {
        IndexRequest<Product> request = IndexRequest.of(i -> i
                .index(indexName)
                .document(product)
        );
        IndexResponse response = client.index(request);
        product.setId(response.id());
        return product;
    }

    public void bulkSave(List<Product> products) throws IOException {
        List<BulkOperation> operations = new ArrayList<>();
        for (Product product : products) {
            operations.add(BulkOperation.of(b -> b
                    .index(IndexOperation.of(i -> i
                            .index(indexName)
                            .document(product)
                    ))
            ));
        }
        client.bulk(BulkRequest.of(b -> b.operations(operations)));
        log.info("Bulk indexed {} products", products.size());
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Optional<Product> findById(String id) throws IOException {
        GetResponse<Product> response = client.get(
                GetRequest.of(g -> g.index(indexName).id(id)),
                Product.class
        );
        if (response.found() && response.source() != null) {
            Product product = response.source();
            product.setId(id);
            return Optional.of(product);
        }
        return Optional.empty();
    }

    public SearchResult search(String query, String category, Double minPrice,
                                Double maxPrice, String sortField, String sortOrder,
                                boolean fuzzy, int page, int pageSize) throws IOException {

        List<Query> mustQueries = new ArrayList<>();
        List<Query> filterQueries = new ArrayList<>();

        // Full-text or fuzzy search
        if (query != null && !query.isBlank()) {
            if (fuzzy) {
                mustQueries.add(Query.of(q -> q
                        .multiMatch(mm -> mm
                                .fields("name^3", "description", "brand^2", "tags")
                                .query(query)
                                .fuzziness("AUTO")
                        )
                ));
            } else {
                mustQueries.add(Query.of(q -> q
                        .multiMatch(mm -> mm
                                .fields("name^3", "description", "brand^2", "tags")
                                .query(query)
                        )
                ));
            }
        }

        // Category filter
        if (category != null && !category.isBlank() && !category.equals("All")) {
            filterQueries.add(Query.of(q -> q
                    .term(t -> t.field("category").value(category))
            ));
        }

        // Price range filter
        if (minPrice != null || maxPrice != null) {
            final Double min = minPrice;
            final Double max = maxPrice;
            filterQueries.add(Query.of(q -> q
                    .range(r -> {
                        var rb = r.field("price");
                        if (min != null) rb = rb.gte(JsonData.of(min));
                        if (max != null) rb = rb.lte(JsonData.of(max));
                        return rb;
                    })
            ));
        }

        // Build bool query
        Query finalQuery;
        if (mustQueries.isEmpty() && filterQueries.isEmpty()) {
            finalQuery = Query.of(q -> q.matchAll(ma -> ma));
        } else {
            List<Query> must = mustQueries;
            List<Query> filter = filterQueries;
            finalQuery = Query.of(q -> q
                    .bool(b -> b
                            .must(must)
                            .filter(filter)
                    )
            );
        }

        final Query searchQuery = finalQuery;
        final int from = page * pageSize;

        SearchRequest.Builder requestBuilder = new SearchRequest.Builder()
                .index(indexName)
                .query(searchQuery)
                .from(from)
                .size(pageSize)
                .highlight(h -> h
                        .fields("name", HighlightField.of(hf -> hf))
                        .fields("description", HighlightField.of(hf -> hf))
                        .preTags("<mark>")
                        .postTags("</mark>")
                );

        // Sorting
        if (sortField != null && !sortField.isBlank()) {
            SortOrder order = "desc".equalsIgnoreCase(sortOrder) ? SortOrder.Desc : SortOrder.Asc;
            requestBuilder.sort(s -> s.field(f -> f.field(sortField).order(order)));
        }

        SearchResponse<Product> response = client.search(requestBuilder.build(), Product.class);

        List<Product> products = new ArrayList<>();
        for (Hit<Product> hit : response.hits().hits()) {
            Product product = hit.source();
            if (product != null) {
                product.setId(hit.id());

                // Apply highlights
                if (hit.highlight().containsKey("name")) {
                    product.setHighlightedName(String.join("...", hit.highlight().get("name")));
                }
                if (hit.highlight().containsKey("description")) {
                    product.setHighlightedDescription(String.join("...", hit.highlight().get("description")));
                }
                products.add(product);
            }
        }

        long totalHits = response.hits().total() != null ? response.hits().total().value() : 0;
        int totalPages = (int) Math.ceil((double) totalHits / pageSize);

        return new SearchResult(products, totalHits, page, pageSize, totalPages);
    }

    public List<String> getCategories() throws IOException {
        SearchResponse<Void> response = client.search(s -> s
                        .index(indexName)
                        .size(0)
                        .aggregations("categories", a -> a
                                .terms(t -> t.field("category").size(50))
                        ),
                Void.class
        );

        List<String> categories = new ArrayList<>();
        categories.add("All");
        response.aggregations().get("categories").sterms().buckets().array()
                .forEach(bucket -> categories.add(bucket.key().stringValue()));
        return categories;
    }

    public long getTotalDocuments() throws IOException {
        SearchResponse<Void> response = client.search(s -> s
                        .index(indexName)
                        .size(0)
                        .query(q -> q.matchAll(m -> m)),
                Void.class
        );
        return response.hits().total() != null ? response.hits().total().value() : 0;
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public Product update(String id, Product product) throws IOException {
        client.update(UpdateRequest.of(u -> u
                        .index(indexName)
                        .id(id)
                        .doc(product)
                ),
                Product.class
        );
        product.setId(id);
        return product;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public void delete(String id) throws IOException {
        client.delete(DeleteRequest.of(d -> d.index(indexName).id(id)));
        log.info("Deleted document with id: {}", id);
    }
}
