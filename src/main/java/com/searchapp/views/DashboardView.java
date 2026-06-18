package com.searchapp.views;

import com.searchapp.model.SearchResult;
import com.searchapp.service.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.util.List;

@Route("dashboard")
@PageTitle("Dashboard | ES + Vaadin")
public class DashboardView extends VerticalLayout {

    private final ProductService productService;

    public DashboardView(ProductService productService) {
        this.productService = productService;
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        add(buildHeader(), buildDashboardContent());
    }

    private HorizontalLayout buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setPadding(true);
        header.getStyle()
                .set("background", "linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%)")
                .set("color", "white")
                .set("align-items", "center");

        H1 title = new H1("📊 Dashboard");
        title.getStyle().set("color", "white").set("margin", "0").set("font-size", "1.8rem");

        Button backBtn = new Button("← Back to Search", e -> UI.getCurrent().navigate(MainView.class));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backBtn.getStyle().set("color", "white");

        HorizontalLayout left = new HorizontalLayout(title);
        left.setFlexGrow(1, left);

        header.add(left, backBtn);
        header.expand(left);
        return header;
    }

    private VerticalLayout buildDashboardContent() {
        VerticalLayout content = new VerticalLayout();
        content.setSizeFull();
        content.getStyle().set("padding", "2rem").set("background", "#f8fafc");

        try {
            long totalDocs = productService.getTotalDocuments();
            List<String> categories = productService.getCategories();

            // Stats cards row
            HorizontalLayout statsRow = new HorizontalLayout();
            statsRow.setWidthFull();
            statsRow.add(
                    statCard("📦 Total Products", String.valueOf(totalDocs), "#0f3460"),
                    statCard("🗂️ Categories", String.valueOf(categories.size() - 1), "#38a169"),
                    statCard("🔍 Search Engine", "Elasticsearch 8.x", "#e53e3e"),
                    statCard("⚡ Framework", "Vaadin 24 + Spring Boot 3", "#d69e2e")
            );

            // Category breakdown
            H2 catTitle = new H2("📋 Category Overview");
            catTitle.getStyle().set("color", "#2d3748").set("margin-top", "2rem");

            VerticalLayout categoryCards = new VerticalLayout();
            categoryCards.setPadding(false);
            categoryCards.setSpacing(false);

            for (String cat : categories) {
                if ("All".equals(cat)) continue;
                SearchResult result = productService.search(
                        null, cat, null, null, null, null, false, 0, 1);

                HorizontalLayout bar = new HorizontalLayout();
                bar.setWidthFull();
                bar.setPadding(true);
                bar.getStyle()
                        .set("background", "white")
                        .set("border-radius", "8px")
                        .set("margin-bottom", "0.5rem")
                        .set("box-shadow", "0 1px 3px rgba(0,0,0,0.1)")
                        .set("align-items", "center");

                Span catName = new Span(cat);
                catName.getStyle().set("font-weight", "600").set("min-width", "150px");

                long count = result.getTotalHits();
                Span countSpan = new Span(count + " products");
                countSpan.getStyle().set("color", "#4a5568").set("margin-left", "1rem");

                // Visual bar
                Div progressBg = new Div();
                progressBg.getStyle()
                        .set("background", "#e2e8f0")
                        .set("border-radius", "4px")
                        .set("height", "8px")
                        .set("flex-grow", "1")
                        .set("margin", "0 1rem");

                Div progressFill = new Div();
                double pct = totalDocs > 0 ? (double) count / totalDocs * 100 : 0;
                progressFill.getStyle()
                        .set("background", "linear-gradient(90deg, #0f3460, #3182ce)")
                        .set("border-radius", "4px")
                        .set("height", "100%")
                        .set("width", pct + "%");
                progressBg.add(progressFill);

                bar.add(catName, progressBg, countSpan);
                bar.expand(progressBg);
                categoryCards.add(bar);
            }

            // Info section
            H2 infoTitle = new H2("ℹ️ Tech Stack Info");
            infoTitle.getStyle().set("color", "#2d3748").set("margin-top", "2rem");

            VerticalLayout infoBox = new VerticalLayout();
            infoBox.getStyle()
                    .set("background", "white")
                    .set("border-radius", "8px")
                    .set("box-shadow", "0 1px 3px rgba(0,0,0,0.1)");

            infoBox.add(
                    infoRow("🔍 Search Engine", "Elasticsearch 8.12 — Full-text, fuzzy, aggregations, highlight"),
                    infoRow("☕ Backend", "Spring Boot 3.2 — REST layer, service, repository pattern"),
                    infoRow("🖥️ Frontend", "Vaadin 24 — 100% Java UI, no HTML/CSS/JS written manually"),
                    infoRow("🐳 Container", "Docker + Docker Compose — one command startup"),
                    infoRow("📦 Dataset", "30 seeded products across 8 categories")
            );

            content.add(statsRow, catTitle, categoryCards, infoTitle, infoBox);

        } catch (IOException e) {
            content.add(new Span("⚠️ Could not load dashboard data: " + e.getMessage()));
        }

        return content;
    }

    private VerticalLayout statCard(String label, String value, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(false);
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "12px")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.1)")
                .set("border-top", "4px solid " + color)
                .set("flex-grow", "1")
                .set("text-align", "center")
                .set("min-width", "150px");

        H2 valueLabel = new H2(value);
        valueLabel.getStyle().set("color", color).set("margin", "0").set("font-size", "2rem");

        Span nameLabel = new Span(label);
        nameLabel.getStyle().set("color", "#4a5568").set("font-size", "0.9rem");

        card.add(valueLabel, nameLabel);
        card.setAlignItems(Alignment.CENTER);
        return card;
    }

    private HorizontalLayout infoRow(String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.getStyle().set("padding", "0.5rem 0").set("border-bottom", "1px solid #e2e8f0");

        Span l = new Span(label);
        l.getStyle().set("font-weight", "600").set("min-width", "160px");

        Span v = new Span(value);
        v.getStyle().set("color", "#4a5568");

        row.add(l, v);
        return row;
    }
}
