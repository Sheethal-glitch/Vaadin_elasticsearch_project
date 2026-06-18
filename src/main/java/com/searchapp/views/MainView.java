package com.searchapp.views;

import com.searchapp.model.Product;
import com.searchapp.model.SearchResult;
import com.searchapp.service.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.util.List;

@Route("")
@PageTitle("Product Search | ES + Vaadin")
public class MainView extends VerticalLayout {

    private final ProductService productService;

    // Search components
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>("Category");
    private final ComboBox<String> sortByField = new ComboBox<>("Sort By");
    private final NumberField minPriceField = new NumberField("Min Price ($)");
    private final NumberField maxPriceField = new NumberField("Max Price ($)");
    private final Checkbox fuzzyToggle = new Checkbox("Fuzzy Search (typo-tolerant)");
    private final Button searchButton = new Button("Search", new Icon(VaadinIcon.SEARCH));
    private final Button clearButton = new Button("Clear", new Icon(VaadinIcon.CLOSE));
    private final Button addButton = new Button("Add Product", new Icon(VaadinIcon.PLUS));

    // Results grid
    private final Grid<Product> resultsGrid = new Grid<>(Product.class, false);
    private final Span totalResultsLabel = new Span();
    private final Span pageInfoLabel = new Span();
    private final Button prevPageBtn = new Button("← Prev");
    private final Button nextPageBtn = new Button("Next →");

    // State
    private int currentPage = 0;
    private static final int PAGE_SIZE = 10;
    private SearchResult lastResult;

    public MainView(ProductService productService) {
        this.productService = productService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        add(buildHeader(), buildSearchPanel(), buildResultsSection());
        loadCategories();
        performSearch();
    }

    // ─── HEADER ───────────────────────────────────────────────────────────────

    private HorizontalLayout buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setPadding(true);
        header.getStyle()
                .set("background", "linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%)")
                .set("color", "white")
                .set("align-items", "center");

        H1 title = new H1("🔍 Product Search");
        title.getStyle().set("color", "white").set("margin", "0").set("font-size", "1.8rem");

        Span subtitle = new Span("Powered by Elasticsearch + Java + Vaadin");
        subtitle.getStyle().set("color", "#a0aec0").set("margin-left", "1rem");

        Button dashboardBtn = new Button("📊 Dashboard", e ->
                UI.getCurrent().navigate(DashboardView.class));
        dashboardBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        dashboardBtn.getStyle().set("color", "white");

        HorizontalLayout left = new HorizontalLayout(title, subtitle);
        left.setAlignItems(Alignment.CENTER);
        left.setFlexGrow(1, left);

        header.add(left, dashboardBtn);
        header.expand(left);
        return header;
    }

    // ─── SEARCH PANEL ─────────────────────────────────────────────────────────

    private VerticalLayout buildSearchPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setWidthFull();
        panel.getStyle()
                .set("background", "#f8fafc")
                .set("border-bottom", "1px solid #e2e8f0")
                .set("padding", "1rem 2rem");

        // Search row
        searchField.setPlaceholder("Search products, brands, descriptions...");
        searchField.setWidthFull();
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.addKeyPressListener(com.vaadin.flow.component.Key.ENTER, e -> {
            currentPage = 0;
            performSearch();
        });

        searchButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        searchButton.getStyle().set("background", "#0f3460").set("color", "white");
        searchButton.addClickListener(e -> { currentPage = 0; performSearch(); });

        clearButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearButton.addClickListener(e -> clearSearch());

        addButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        addButton.addClickListener(e -> openAddDialog());

        HorizontalLayout searchRow = new HorizontalLayout(searchField, searchButton, clearButton, addButton);
        searchRow.setWidthFull();
        searchRow.setAlignItems(Alignment.BASELINE);
        searchRow.expand(searchField);

        // Filters row
        categoryFilter.setPlaceholder("All Categories");
        categoryFilter.setClearButtonVisible(true);

        sortByField.setItems("Relevance", "Price: Low to High", "Price: High to Low", "Rating", "Newest");
        sortByField.setValue("Relevance");

        minPriceField.setMin(0);
        minPriceField.setPlaceholder("0");
        maxPriceField.setMin(0);
        maxPriceField.setPlaceholder("9999");

        HorizontalLayout filtersRow = new HorizontalLayout(
                categoryFilter, sortByField, minPriceField, maxPriceField, fuzzyToggle);
        filtersRow.setAlignItems(Alignment.BASELINE);
        filtersRow.setWidthFull();

        panel.add(searchRow, filtersRow);
        return panel;
    }

    // ─── RESULTS SECTION ──────────────────────────────────────────────────────

    private VerticalLayout buildResultsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSizeFull();
        section.setPadding(true);
        section.getStyle().set("padding", "1rem 2rem");

        configureGrid();

        // Pagination row
        prevPageBtn.addClickListener(e -> { if (currentPage > 0) { currentPage--; performSearch(); } });
        nextPageBtn.addClickListener(e -> {
            if (lastResult != null && currentPage < lastResult.getTotalPages() - 1) {
                currentPage++;
                performSearch();
            }
        });
        prevPageBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextPageBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout paginationBar = new HorizontalLayout(
                totalResultsLabel, prevPageBtn, pageInfoLabel, nextPageBtn);
        paginationBar.setWidthFull();
        paginationBar.setAlignItems(Alignment.CENTER);
        paginationBar.expand(totalResultsLabel);

        section.add(paginationBar, resultsGrid);
        section.expand(resultsGrid);
        return section;
    }

    private void configureGrid() {
        resultsGrid.setSizeFull();
        resultsGrid.getStyle().set("border-radius", "8px").set("box-shadow", "0 1px 3px rgba(0,0,0,0.1)");

        resultsGrid.addColumn(Product::getName).setHeader("Product Name").setFlexGrow(2).setKey("name");
        resultsGrid.addColumn(Product::getCategory).setHeader("Category").setWidth("130px").setFlexGrow(0);
        resultsGrid.addColumn(Product::getBrand).setHeader("Brand").setWidth("120px").setFlexGrow(0);
        resultsGrid.addColumn(p -> p.getPrice() != null ? String.format("$%.2f", p.getPrice()) : "-")
                .setHeader("Price").setWidth("110px").setFlexGrow(0);
        resultsGrid.addColumn(p -> p.getRating() != null ? String.format("⭐ %.1f", p.getRating()) : "-")
                .setHeader("Rating").setWidth("100px").setFlexGrow(0);
        resultsGrid.addColumn(p -> p.getStock() != null ? p.getStock() + " units" : "-")
                .setHeader("Stock").setWidth("100px").setFlexGrow(0);

        // Action buttons column
        resultsGrid.addComponentColumn(product -> {
            Button viewBtn = new Button(new Icon(VaadinIcon.EYE));
            viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            viewBtn.getStyle().set("color", "#3182ce");
            viewBtn.addClickListener(e -> openViewDialog(product));

            Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            editBtn.getStyle().set("color", "#38a169");
            editBtn.addClickListener(e -> openEditDialog(product));

            Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.addClickListener(e -> confirmDelete(product));

            return new HorizontalLayout(viewBtn, editBtn, deleteBtn);
        }).setHeader("Actions").setWidth("140px").setFlexGrow(0);
    }

    // ─── SEARCH LOGIC ─────────────────────────────────────────────────────────

    private void performSearch() {
        try {
            String query = searchField.getValue();
            String category = categoryFilter.getValue();
            Double minPrice = minPriceField.getValue();
            Double maxPrice = maxPriceField.getValue();
            boolean fuzzy = fuzzyToggle.getValue();

            String[] sort = parseSortOption(sortByField.getValue());

            SearchResult result = productService.search(
                    query, category, minPrice, maxPrice,
                    sort[0], sort[1], fuzzy, currentPage, PAGE_SIZE);

            lastResult = result;
            resultsGrid.setItems(result.getProducts());

            totalResultsLabel.setText("Found " + result.getTotalHits() + " results");
            totalResultsLabel.getStyle().set("color", "#4a5568").set("font-weight", "600");

            int totalPages = Math.max(result.getTotalPages(), 1);
            pageInfoLabel.setText("Page " + (currentPage + 1) + " of " + totalPages);
            prevPageBtn.setEnabled(currentPage > 0);
            nextPageBtn.setEnabled(currentPage < result.getTotalPages() - 1);

        } catch (IOException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private String[] parseSortOption(String option) {
        if (option == null) return new String[]{"", "asc"};
        return switch (option) {
            case "Price: Low to High" -> new String[]{"price", "asc"};
            case "Price: High to Low" -> new String[]{"price", "desc"};
            case "Rating" -> new String[]{"rating", "desc"};
            case "Newest" -> new String[]{"createdAt", "desc"};
            default -> new String[]{"", "asc"};
        };
    }

    private void clearSearch() {
        searchField.clear();
        categoryFilter.clear();
        sortByField.setValue("Relevance");
        minPriceField.clear();
        maxPriceField.clear();
        fuzzyToggle.setValue(false);
        currentPage = 0;
        performSearch();
    }

    private void loadCategories() {
        try {
            List<String> categories = productService.getCategories();
            categoryFilter.setItems(categories);
        } catch (IOException e) {
            showError("Could not load categories");
        }
    }

    // ─── DIALOGS ──────────────────────────────────────────────────────────────

    private void openViewDialog(Product product) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("📦 " + product.getName());
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.add(
                detail("Category", product.getCategory()),
                detail("Brand", product.getBrand()),
                detail("Price", product.getPrice() != null ? String.format("$%.2f", product.getPrice()) : "-"),
                detail("Rating", product.getRating() != null ? String.format("%.1f / 5.0", product.getRating()) : "-"),
                detail("Stock", product.getStock() != null ? product.getStock() + " units" : "-"),
                detail("Tags", product.getTags() != null ? String.join(", ", product.getTags()) : "-"),
                detail("Description", product.getDescription())
        );
        dialog.add(content);

        Button closeBtn = new Button("Close", e -> dialog.close());
        closeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        dialog.getFooter().add(closeBtn);
        dialog.open();
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("➕ Add New Product");
        dialog.setWidth("500px");

        TextField name = new TextField("Product Name");
        name.setWidthFull();
        TextField category = new TextField("Category");
        category.setWidthFull();
        TextField brand = new TextField("Brand");
        brand.setWidthFull();
        NumberField price = new NumberField("Price ($)");
        price.setWidthFull();
        NumberField rating = new NumberField("Rating (0-5)");
        rating.setWidthFull();
        NumberField stock = new NumberField("Stock");
        stock.setWidthFull();
        TextField tags = new TextField("Tags (comma separated)");
        tags.setWidthFull();
        com.vaadin.flow.component.textfield.TextArea desc =
                new com.vaadin.flow.component.textfield.TextArea("Description");
        desc.setWidthFull();

        VerticalLayout form = new VerticalLayout(name, category, brand, price, rating, stock, tags, desc);
        form.setPadding(false);
        dialog.add(form);

        Button saveBtn = new Button("Save", e -> {
            try {
                Product p = Product.builder()
                        .name(name.getValue())
                        .category(category.getValue())
                        .brand(brand.getValue())
                        .price(price.getValue())
                        .rating(rating.getValue())
                        .stock(stock.getValue() != null ? stock.getValue().intValue() : 0)
                        .tags(tags.getValue().isBlank() ? List.of() :
                                List.of(tags.getValue().split(",\\s*")))
                        .description(desc.getValue())
                        .build();
                productService.create(p);
                dialog.close();
                showSuccess("Product added successfully!");
                loadCategories();
                currentPage = 0;
                performSearch();
            } catch (IOException ex) {
                showError("Failed to add product: " + ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private void openEditDialog(Product product) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("✏️ Edit Product");
        dialog.setWidth("500px");

        TextField name = new TextField("Product Name");
        name.setValue(product.getName() != null ? product.getName() : "");
        name.setWidthFull();

        TextField category = new TextField("Category");
        category.setValue(product.getCategory() != null ? product.getCategory() : "");
        category.setWidthFull();

        TextField brand = new TextField("Brand");
        brand.setValue(product.getBrand() != null ? product.getBrand() : "");
        brand.setWidthFull();

        NumberField price = new NumberField("Price ($)");
        if (product.getPrice() != null) price.setValue(product.getPrice());
        price.setWidthFull();

        NumberField rating = new NumberField("Rating (0-5)");
        if (product.getRating() != null) rating.setValue(product.getRating());
        rating.setWidthFull();

        NumberField stock = new NumberField("Stock");
        if (product.getStock() != null) stock.setValue(product.getStock().doubleValue());
        stock.setWidthFull();

        com.vaadin.flow.component.textfield.TextArea desc =
                new com.vaadin.flow.component.textfield.TextArea("Description");
        desc.setValue(product.getDescription() != null ? product.getDescription() : "");
        desc.setWidthFull();

        VerticalLayout form = new VerticalLayout(name, category, brand, price, rating, stock, desc);
        form.setPadding(false);
        dialog.add(form);

        Button updateBtn = new Button("Update", e -> {
            try {
                product.setName(name.getValue());
                product.setCategory(category.getValue());
                product.setBrand(brand.getValue());
                product.setPrice(price.getValue());
                product.setRating(rating.getValue());
                product.setStock(stock.getValue() != null ? stock.getValue().intValue() : 0);
                product.setDescription(desc.getValue());
                productService.update(product.getId(), product);
                dialog.close();
                showSuccess("Product updated successfully!");
                loadCategories();
                performSearch();
            } catch (IOException ex) {
                showError("Failed to update: " + ex.getMessage());
            }
        });
        updateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        dialog.getFooter().add(cancelBtn, updateBtn);
        dialog.open();
    }

    private void confirmDelete(Product product) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("🗑️ Delete Product");
        dialog.add(new Paragraph("Are you sure you want to delete \"" + product.getName() + "\"? This cannot be undone."));

        Button confirmBtn = new Button("Delete", e -> {
            try {
                productService.delete(product.getId());
                dialog.close();
                showSuccess("Product deleted.");
                currentPage = 0;
                performSearch();
                loadCategories();
            } catch (IOException ex) {
                showError("Failed to delete: " + ex.getMessage());
            }
        });
        confirmBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        dialog.getFooter().add(cancelBtn, confirmBtn);
        dialog.open();
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────

    private HorizontalLayout detail(String label, String value) {
        Span labelSpan = new Span(label + ": ");
        labelSpan.getStyle().set("font-weight", "bold").set("min-width", "100px");
        Span valueSpan = new Span(value != null ? value : "-");
        return new HorizontalLayout(labelSpan, valueSpan);
    }

    private void showSuccess(String msg) {
        Notification n = Notification.show(msg, 3000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String msg) {
        Notification n = Notification.show(msg, 4000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
