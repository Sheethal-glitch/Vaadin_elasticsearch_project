# 🔍 Elasticsearch + Java + Vaadin — Product Search Application

A full-stack **100% Java** search application built with:
- **Elasticsearch 8.x** — search engine
- **Spring Boot 3.2** — backend framework
- **Vaadin 24** — Java UI (zero HTML/CSS/JS written manually)
- **Docker** — containerized setup

---

## 📋 Features

| Feature | Description |
|---|---|
| 🔍 Full-text Search | Search across name, description, brand, tags |
| 🎯 Category Filter | Filter results by product category |
| 💰 Price Range Filter | Set min and max price |
| 📊 Sort Options | Sort by price, rating, newest, relevance |
| ✨ Fuzzy Search | Typo-tolerant searching |
| 🏷️ Highlighted Results | Keywords highlighted in results |
| 📄 Pagination | Navigate through result pages |
| ➕ Add Product | Create new product documents |
| ✏️ Edit Product | Update existing products |
| 🗑️ Delete Product | Remove products |
| 👁️ View Details | Full product detail dialog |
| 📊 Dashboard | Stats, category breakdown, tech info |

---

## 💻 Run Locally (No Docker — Java + Maven + Elasticsearch only)

### Prerequisites
- Java JDK 17+ installed and on PATH (`java -version`)
- Maven 3.9+ installed and on PATH (`mvn -version`)
- Elasticsearch 8.x downloaded and running on `localhost:9200`
  - Download: https://www.elastic.co/downloads/elasticsearch
  - Unzip, then run `bin\elasticsearch.bat` (Windows) from inside the extracted folder
  - In `config\elasticsearch.yml`, make sure security is off for local dev:
    ```
    xpack.security.enabled: false
    discovery.type: single-node
    ```
  - Verify it's running: open `http://localhost:9200` in a browser — you should see a JSON response

### Run the app
Open CMD in the project folder (where `pom.xml` is) and run:
```
mvn clean spring-boot:run
```

Maven will download all dependencies the first time (a few minutes), then start the app.

### Open it
```
http://localhost:8080
```

---

## 🐳 Run with Docker (Optional — Later)

### Prerequisites
- Docker Desktop installed and running
- Ports **8080** and **9200** free on your machine

### Step 1: Open terminal in project folder
```bash
cd es-vaadin-project
```

### Step 2: Start everything with one command
```bash
docker-compose up --build
```

This will:
1. Pull and start Elasticsearch
2. Build and start the Spring Boot + Vaadin app
3. Auto-seed 30 products into the index

### Step 3: Open the app
```
http://localhost:8080
```

### Step 4: Stop the app
```bash
docker-compose down
```

---

## 📁 Project Structure

```
es-vaadin-project/
├── src/main/java/com/searchapp/
│   ├── SearchApplication.java          # Main entry point
│   ├── config/
│   │   └── ElasticsearchConfig.java    # ES client configuration
│   ├── model/
│   │   ├── Product.java                # Document POJO
│   │   └── SearchResult.java          # Search result wrapper
│   ├── repository/
│   │   └── ProductRepository.java     # All ES query logic
│   ├── service/
│   │   └── ProductService.java        # Business logic + data seeding
│   └── views/
│       ├── MainView.java              # Search UI (home page)
│       └── DashboardView.java         # Stats & aggregations
├── src/main/resources/
│   └── application.properties
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

---

## 🔌 Elasticsearch Index Mapping

```json
{
  "mappings": {
    "properties": {
      "name":        { "type": "text",    "analyzer": "standard" },
      "description": { "type": "text",    "analyzer": "standard" },
      "category":    { "type": "keyword" },
      "brand":       { "type": "keyword" },
      "price":       { "type": "double"  },
      "rating":      { "type": "float"   },
      "stock":       { "type": "integer" },
      "tags":        { "type": "keyword" },
      "createdAt":   { "type": "date"    }
    }
  }
}
```

---

## 🧪 Test Elasticsearch Directly

```bash
# Check cluster health
curl http://localhost:9200/_cluster/health

# Count documents
curl http://localhost:9200/products/_count

# Search manually
curl -X GET "http://localhost:9200/products/_search" \
  -H "Content-Type: application/json" \
  -d '{"query": {"match": {"name": "laptop"}}}'
```

---

## 🛠️ Tech Stack Details

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Language |
| Spring Boot | 3.2.0 | Backend framework |
| Vaadin | 24.3.1 | Java UI framework |
| Elasticsearch | 8.12.0 | Search engine |
| elasticsearch-java | 8.12.0 | Official ES Java client |
| Lombok | Latest | Reduce boilerplate |
| Jackson | Latest | JSON serialization |
| Maven | 3.9+ | Build tool |
| Docker | Latest | Containerization |

---

## 📸 App Pages

| URL | Page |
|---|---|
| `http://localhost:8080` | 🔍 Main Search Page |
| `http://localhost:8080/dashboard` | 📊 Dashboard & Stats |

---

## ⚠️ Troubleshooting

**App can't connect to Elasticsearch?**
- Make sure ES is running: `curl http://localhost:9200`
- Check ES container logs: `docker logs es-search-engine`

**Port already in use?**
- Change `server.port` in `application.properties`
- Change port mappings in `docker-compose.yml`

**Build fails?**
- Ensure Java 17+ is installed: `java -version`
- Ensure Maven 3.9+ is installed: `mvn -version`

---

## 👨‍💻 Author Notes

This project demonstrates:
- Proper ES mapping definition (not auto-mapping)
- The new `elasticsearch-java` 8.x client (not deprecated RHLC)
- Clean layered architecture: config → model → repository → service → view
- CRUD operations all wired to ES
- Fuzzy search, multi-field search, range queries, aggregations
- 100% Java stack — no HTML, CSS, or JavaScript written
