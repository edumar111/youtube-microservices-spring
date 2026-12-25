# T1 · 4 — Arquitectura hexagonal

- Rama base: `t1_episodio_04_base`
- Rama final: `t1_episodio_04_final`

## Objetivo

Convertir `product-service` en un servicio hexagonal. El dominio define puertos y casos de uso; la web y la base de
datos son adaptadores que se conectan a ellos. Los datos pasan de la memoria a H2 y los errores se responden con
`ProblemDetail`.

`Product` y `ProductController` del episodio 2 se eliminan: sus versiones nuevas viven en `domain/model` y en
`infrastructure/adapter/in/web`.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_04_base                    # el proyecto al empezar el video
git diff t1_episodio_04_base..t1_episodio_04_final                # todo lo que cambia
git checkout t1_episodio_04_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `product-service/pom.xml` | 25 | 1 |
| eliminado | `product-service/src/main/java/academy/digitallab/onlinestore/product/Product.java` | 0 | 5 |
| eliminado | `product-service/src/main/java/academy/digitallab/onlinestore/product/ProductController.java` | 0 | 23 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/ProductServiceApplication.java` | 7 | 1 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/exception/InsufficientStockException.java` | 11 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/exception/NotFoundException.java` | 11 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Category.java` | 11 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Product.java` | 35 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/CategoryUseCase.java` | 21 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/ProductUseCase.java` | 26 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/out/CategoryRepositoryPort.java` | 20 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/out/ProductRepositoryPort.java` | 23 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/CategoryService.java` | 56 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java` | 105 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/CategoryController.java` | 62 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/GlobalExceptionHandler.java` | 25 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/ProductController.java` | 73 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/WebMapper.java` | 51 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/CategoryDtos.java` | 18 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/ProductDtos.java` | 42 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/CategoryJpaRepository.java` | 7 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/CategoryPersistenceAdapter.java` | 43 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductJpaRepository.java` | 11 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceAdapter.java` | 49 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceMapper.java` | 57 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/CategoryEntity.java` | 47 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/ProductEntity.java` | 105 | 0 |
| modificado | `product-service/src/main/resources/application.yml` | 26 | 0 |
| nuevo | `product-service/src/main/resources/data.sql` | 19 | 0 |
| nuevo | `product-service/src/main/resources/schema.sql` | 16 | 0 |

## Código que se modifica

### `product-service/pom.xml`

````diff
@@ -13,13 +13,37 @@
 
     <artifactId>product-service</artifactId>
     <name>product-service</name>
-    <description>Catálogo de productos</description>
+    <description>Catálogo de productos y categorías (arquitectura hexagonal)</description>
 
     <dependencies>
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-web</artifactId>
         </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-data-jpa</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-validation</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-actuator</artifactId>
+        </dependency>
+
+        <dependency>
+            <groupId>com.h2database</groupId>
+            <artifactId>h2</artifactId>
+            <scope>runtime</scope>
+        </dependency>
+        <!-- Consola web de H2: en Boot 4 vive en su propio módulo -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-h2console</artifactId>
+            <scope>runtime</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/ProductServiceApplication.java`

````diff
@@ -3,7 +3,13 @@ package academy.digitallab.onlinestore.product;
 import org.springframework.boot.SpringApplication;
 import org.springframework.boot.autoconfigure.SpringBootApplication;
 
-/** Product Service — catálogo de productos. */
+/**
+ * Product Service — catálogo de productos y categorías.
+ *
+ * <p>Arquitectura hexagonal: el dominio (modelos, puertos y casos de uso) no conoce
+ * Spring ni JPA. La infraestructura provee los adaptadores REST (entrada) y de
+ * persistencia (salida).
+ */
 @SpringBootApplication
 public class ProductServiceApplication {
 
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -1,6 +1,32 @@
 spring:
   application:
     name: product-service
+  datasource:
+    url: jdbc:h2:mem:productdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
+    driver-class-name: org.h2.Driver
+    username: sa
+    password:
+  h2:
+    console:
+      enabled: true
+  jpa:
+    hibernate:
+      ddl-auto: none
+    open-in-view: false
+    show-sql: false
+  sql:
+    init:
+      mode: always
 
 server:
   port: 8091
+
+management:
+  endpoints:
+    web:
+      exposure:
+        include: health,info,metrics
+  endpoint:
+    health:
+      probes:
+        enabled: true
````

## Código nuevo

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/exception/InsufficientStockException.java`

````java
package academy.digitallab.onlinestore.product.domain.exception;

/**
 * Regla de negocio: no se puede descontar más stock del disponible.
 * La capa de infraestructura la traduce a HTTP 409 (Conflict).
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/exception/NotFoundException.java`

````java
package academy.digitallab.onlinestore.product.domain.exception;

/**
 * Se lanza cuando un recurso del dominio (producto o categoría) no existe.
 * La capa de infraestructura la traduce a HTTP 404.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Category.java`

````java
package academy.digitallab.onlinestore.product.domain.model;

/**
 * Modelo de dominio puro de Categoría. Inmutable (record), sin dependencias de JPA ni Spring.
 */
public record Category(Long id, String name) {

    public Category withId(Long newId) {
        return new Category(newId, name);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Product.java`

````java
package academy.digitallab.onlinestore.product.domain.model;

import java.time.LocalDate;

/**
 * Modelo de dominio puro de Producto. Inmutable (record), sin JPA ni Spring.
 * Los cambios de estado producen una nueva instancia (métodos {@code with...}).
 */
public record Product(
        Long id,
        String name,
        String description,
        Double stock,
        Double price,
        String status,
        LocalDate createdAt,
        Category category
) {

    public Product withId(Long newId) {
        return new Product(newId, name, description, stock, price, status, createdAt, category);
    }

    public Product withStatus(String newStatus) {
        return new Product(id, name, description, stock, price, newStatus, createdAt, category);
    }

    public Product withStock(Double newStock) {
        return new Product(id, name, description, newStock, price, status, createdAt, category);
    }

    public Product withCreatedAt(LocalDate date) {
        return new Product(id, name, description, stock, price, status, date, category);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/CategoryUseCase.java`

````java
package academy.digitallab.onlinestore.product.domain.port.in;

import academy.digitallab.onlinestore.product.domain.model.Category;

import java.util.List;

/**
 * Puerto de entrada: casos de uso de categorías.
 */
public interface CategoryUseCase {

    List<Category> findAll();

    Category findById(Long id);

    Category create(Category category);

    Category update(Long id, Category category);

    void delete(Long id);
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/ProductUseCase.java`

````java
package academy.digitallab.onlinestore.product.domain.port.in;

import academy.digitallab.onlinestore.product.domain.model.Product;

import java.util.List;

/**
 * Puerto de entrada: casos de uso del catálogo de productos.
 * Es la API del dominio que consumen los adaptadores de entrada (REST).
 */
public interface ProductUseCase {

    List<Product> findAll();

    Product findById(Long id);

    List<Product> findByCategory(Long categoryId);

    Product create(Product product);

    Product update(Long id, Product product);

    Product delete(Long id);

    Product updateStock(Long id, Double quantity);
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/out/CategoryRepositoryPort.java`

````java
package academy.digitallab.onlinestore.product.domain.port.out;

import academy.digitallab.onlinestore.product.domain.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia de categorías.
 */
public interface CategoryRepositoryPort {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    Category save(Category category);

    void deleteById(Long id);
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/out/ProductRepositoryPort.java`

````java
package academy.digitallab.onlinestore.product.domain.port.out;

import academy.digitallab.onlinestore.product.domain.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia de productos. El dominio depende de esta
 * abstracción; la implementación concreta (JPA/PostgreSQL) vive en infraestructura.
 */
public interface ProductRepositoryPort {

    List<Product> findAll();

    Optional<Product> findById(Long id);

    List<Product> findByCategoryId(Long categoryId);

    Product save(Product product);

    void deleteById(Long id);
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/CategoryService.java`

````java
package academy.digitallab.onlinestore.product.domain.service;

import academy.digitallab.onlinestore.product.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.product.domain.model.Category;
import academy.digitallab.onlinestore.product.domain.port.in.CategoryUseCase;
import academy.digitallab.onlinestore.product.domain.port.out.CategoryRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de los casos de uso de categoría.
 */
@Service
public class CategoryService implements CategoryUseCase {

    private final CategoryRepositoryPort categoryRepository;

    public CategoryService(CategoryRepositoryPort categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    @Override
    @Transactional
    public Category create(Category category) {
        return categoryRepository.save(new Category(null, category.name()));
    }

    @Override
    @Transactional
    public Category update(Long id, Category changes) {
        Category current = findById(id);
        return categoryRepository.save(new Category(current.id(), changes.name()));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id);
        categoryRepository.deleteById(id);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java`

````java
package academy.digitallab.onlinestore.product.domain.service;

import academy.digitallab.onlinestore.product.domain.exception.InsufficientStockException;
import academy.digitallab.onlinestore.product.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import academy.digitallab.onlinestore.product.domain.port.out.CategoryRepositoryPort;
import academy.digitallab.onlinestore.product.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de los casos de uso de producto. Contiene la lógica de negocio
 * y depende solo de puertos de salida (inyección por constructor).
 */
@Service
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort productRepository;
    private final CategoryRepositoryPort categoryRepository;

    public ProductService(ProductRepositoryPort productRepository,
                          CategoryRepositoryPort categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @Override
    @Transactional
    public Product create(Product product) {
        if (product.category() == null || product.category().id() == null) {
            throw new NotFoundException("Category is required to create a product");
        }
        categoryRepository.findById(product.category().id())
                .orElseThrow(() -> new NotFoundException("Category not found: " + product.category().id()));

        Product toCreate = new Product(
                null,
                product.name(),
                product.description(),
                product.stock(),
                product.price(),
                "CREATED",
                LocalDate.now(),
                product.category());
        return productRepository.save(toCreate);
    }

    @Override
    @Transactional
    public Product update(Long id, Product changes) {
        Product current = findById(id);
        Product updated = new Product(
                current.id(),
                changes.name() != null ? changes.name() : current.name(),
                changes.description() != null ? changes.description() : current.description(),
                current.stock(),
                changes.price() != null ? changes.price() : current.price(),
                current.status(),
                current.createdAt(),
                current.category());
        return productRepository.save(updated);
    }

    @Override
    @Transactional
    public Product delete(Long id) {
        Product current = findById(id);
        return productRepository.save(current.withStatus("DELETED"));
    }

    @Override
    @Transactional
    public Product updateStock(Long id, Double quantity) {
        Product current = findById(id);
        double newStock = current.stock() - quantity;
        if (newStock < 0) {
            throw new InsufficientStockException(
                    "Insufficient stock for product " + id + ": have " + current.stock() + ", requested " + quantity);
        }
        return productRepository.save(current.withStock(newStock));
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/CategoryController.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.product.domain.model.Category;
import academy.digitallab.onlinestore.product.domain.port.in.CategoryUseCase;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.CategoryDtos.CategoryRequest;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.CategoryDtos.CategoryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador de entrada REST para categorías.
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryUseCase categoryUseCase;
    private final WebMapper mapper;

    public CategoryController(CategoryUseCase categoryUseCase, WebMapper mapper) {
        this.categoryUseCase = categoryUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CategoryResponse> listAll() {
        return categoryUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse getById(@PathVariable Long id) {
        return mapper.toResponse(categoryUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        Category created = categoryUseCase.create(new Category(null, request.name()));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return mapper.toResponse(categoryUseCase.update(id, new Category(id, request.name())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/GlobalExceptionHandler.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.product.domain.exception.InsufficientStockException;
import academy.digitallab.onlinestore.product.domain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce excepciones de dominio a respuestas HTTP usando ProblemDetail (RFC 7807).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/ProductController.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductRequest;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductResponse;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador de entrada REST para productos.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductUseCase productUseCase;
    private final WebMapper mapper;

    public ProductController(ProductUseCase productUseCase, WebMapper mapper) {
        this.productUseCase = productUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ProductResponse> listAll() {
        return productUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/category")
    public List<ProductResponse> listByCategory(@RequestParam Long id) {
        return productUseCase.findByCategory(id).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return mapper.toResponse(productUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        Product created = productUseCase.create(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @RequestBody ProductUpdateRequest request) {
        return mapper.toResponse(productUseCase.update(id, mapper.toDomain(request)));
    }

    @DeleteMapping("/{id}")
    public ProductResponse delete(@PathVariable Long id) {
        return mapper.toResponse(productUseCase.delete(id));
    }

    @GetMapping("/{id}/stock")
    public ProductResponse updateStock(@PathVariable Long id, @RequestParam Double quantity) {
        return mapper.toResponse(productUseCase.updateStock(id, quantity));
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/WebMapper.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.product.domain.model.Category;
import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.CategoryDtos.CategoryResponse;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductRequest;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductResponse;
import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.ProductDtos.ProductUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Traduce entre DTOs de la API y modelos de dominio.
 */
@Component
public class WebMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponse(category.id(), category.name());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.id(),
                product.name(),
                product.description(),
                product.stock(),
                product.price(),
                product.status(),
                product.createdAt(),
                toResponse(product.category()));
    }

    public Product toDomain(ProductRequest request) {
        return new Product(
                null,
                request.name(),
                request.description(),
                request.stock(),
                request.price(),
                null,
                null,
                new Category(request.categoryId(), null));
    }

    public Product toDomain(ProductUpdateRequest request) {
        return new Product(null, request.name(), request.description(), null, request.price(), null, null, null);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/CategoryDtos.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTOs de categoría para la API REST. Desacoplan el contrato HTTP del modelo de dominio.
 */
public final class CategoryDtos {

    private CategoryDtos() {
    }

    public record CategoryRequest(@NotBlank String name) {
    }

    public record CategoryResponse(Long id, String name) {
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/ProductDtos.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto;

import academy.digitallab.onlinestore.product.infrastructure.adapter.in.web.dto.CategoryDtos.CategoryResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * DTOs de producto para la API REST.
 */
public final class ProductDtos {

    private ProductDtos() {
    }

    public record ProductRequest(
            @NotBlank String name,
            String description,
            @NotNull @PositiveOrZero Double stock,
            @NotNull @PositiveOrZero Double price,
            @NotNull Long categoryId) {
    }

    public record ProductUpdateRequest(
            String name,
            String description,
            Double price) {
    }

    public record ProductResponse(
            Long id,
            String name,
            String description,
            Double stock,
            Double price,
            String status,
            LocalDate createdAt,
            CategoryResponse category) {
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/CategoryJpaRepository.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, Long> {
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/CategoryPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.domain.model.Category;
import academy.digitallab.onlinestore.product.domain.port.out.CategoryRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida que implementa {@link CategoryRepositoryPort} con Spring Data JPA.
 */
@Component
public class CategoryPersistenceAdapter implements CategoryRepositoryPort {

    private final CategoryJpaRepository jpaRepository;
    private final ProductPersistenceMapper mapper;

    public CategoryPersistenceAdapter(CategoryJpaRepository jpaRepository, ProductPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Category save(Category category) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(category)));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductJpaRepository.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findByCategoryId(Long categoryId);
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida que implementa el puerto {@link ProductRepositoryPort}
 * usando Spring Data JPA. Convierte entidades a dominio con el mapper.
 */
@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final ProductJpaRepository jpaRepository;
    private final ProductPersistenceMapper mapper;

    public ProductPersistenceAdapter(ProductJpaRepository jpaRepository, ProductPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Product> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return jpaRepository.findByCategoryId(categoryId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Product save(Product product) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(product)));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceMapper.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.domain.model.Category;
import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity.CategoryEntity;
import academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

/**
 * Traduce entre entidades JPA (infraestructura) y modelos de dominio.
 * Aísla el dominio de los detalles de persistencia.
 */
@Component
public class ProductPersistenceMapper {

    public Category toDomain(CategoryEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Category(entity.getId(), entity.getName());
    }

    public CategoryEntity toEntity(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryEntity(category.id(), category.name());
    }

    public Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getStock(),
                entity.getPrice(),
                entity.getStatus(),
                entity.getCreateAt(),
                toDomain(entity.getCategory()));
    }

    public ProductEntity toEntity(Product product) {
        ProductEntity entity = new ProductEntity();
        entity.setId(product.id());
        entity.setName(product.name());
        entity.setDescription(product.description());
        entity.setStock(product.stock());
        entity.setPrice(product.price());
        entity.setStatus(product.status());
        entity.setCreateAt(product.createdAt());
        entity.setCategory(toEntity(product.category()));
        return entity;
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/CategoryEntity.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA de categoría. Vive en infraestructura, separada del modelo de dominio.
 */
@Entity
@Table(name = "tbl_categories")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    protected CategoryEntity() {
    }

    public CategoryEntity(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/ProductEntity.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Entidad JPA de producto. Vive en infraestructura, separada del modelo de dominio.
 */
@Entity
@Table(name = "tbl_products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private Double stock;
    private Double price;
    private String status;

    @Column(name = "create_at")
    private LocalDate createAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    public ProductEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getStock() {
        return stock;
    }

    public void setStock(Double stock) {
        this.stock = stock;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDate createAt) {
        this.createAt = createAt;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryEntity category) {
        this.category = category;
    }
}
````

### `product-service/src/main/resources/data.sql`

````sql
-- Semillas del catálogo. IDs explícitos estables (para que las FK y las referencias entre
-- servicios sean consistentes entre reinicios) + reinicio de la secuencia IDENTITY a 100
-- para que los registros creados en runtime no colisionen con las semillas.
DELETE FROM tbl_products;
DELETE FROM tbl_categories;

INSERT INTO tbl_categories (id, name) VALUES (1, 'shoes');
INSERT INTO tbl_categories (id, name) VALUES (2, 'books');
INSERT INTO tbl_categories (id, name) VALUES (3, 'electronics');

INSERT INTO tbl_products (id, name, description, stock, price, status, create_at, category_id)
VALUES (1, 'adidas Cloudfoam Ultimate', 'Zapatilla running CLOUDFOAM ULTIMATE de ADIDAS, color negro', 5, 178.89, 'CREATED', DATE '2018-09-05', 1);
INSERT INTO tbl_products (id, name, description, stock, price, status, create_at, category_id)
VALUES (2, 'under armour Micro G Assert 7', 'Malla ligera y transpirable con refuerzos de cuero para estabilidad', 4, 12.5, 'CREATED', DATE '2018-09-05', 1);
INSERT INTO tbl_products (id, name, description, stock, price, status, create_at, category_id)
VALUES (3, 'Spring Boot in Action', 'Craig Walls, autor de Spring in Action', 12, 40.06, 'CREATED', DATE '2018-09-05', 2);

ALTER TABLE tbl_categories ALTER COLUMN id RESTART WITH 100;
ALTER TABLE tbl_products ALTER COLUMN id RESTART WITH 100;
````

### `product-service/src/main/resources/schema.sql`

````sql
-- Esquema de la base de datos (ddl-auto=none; inicialización por script)
CREATE TABLE IF NOT EXISTS tbl_categories (
    id   BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS tbl_products (
    id          BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name        VARCHAR(255),
    description VARCHAR(1000),
    stock       DOUBLE PRECISION,
    price       DOUBLE PRECISION,
    status      VARCHAR(50),
    create_at   DATE,
    category_id BIGINT REFERENCES tbl_categories (id)
);
````

## Probar

```bash
./mvnw -pl product-service spring-boot:run
curl http://localhost:8091/products/1
curl -i http://localhost:8091/products/999
curl -i "http://localhost:8091/products/1/stock?quantity=999"
```

Resultado esperado:

- El producto 1, con su categoría `shoes` y 5 unidades de stock.
- `404` con `"detail":"Product not found: 999"`.
- `409` con `"detail":"Insufficient stock for product 1: have 5.0, requested 999.0"`.

La consola de H2 está en http://localhost:8091/h2-console (JDBC URL `jdbc:h2:mem:productdb`, usuario `sa`, sin contraseña).
