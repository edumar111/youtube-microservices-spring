# T1 · 5 — De uno a tres servicios: Customer y Shopping

- Rama base: `t1_episodio_05_base`
- Rama final: `t1_episodio_05_final`

## Objetivo

Añadir `customer-service` (clientes y regiones) y `shopping-service` (facturas) con la misma estructura hexagonal, cada
uno con su base de datos. Shopping guarda solo `customerId` y `productId`: todavía no pregunta nada a los otros
servicios.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_05_base                    # el proyecto al empezar el video
git diff t1_episodio_05_base..t1_episodio_05_final                # todo lo que cambia
git checkout t1_episodio_05_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| nuevo | `customer-service/pom.xml` | 58 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/CustomerServiceApplication.java` | 15 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/exception/NotFoundException.java` | 10 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/model/Customer.java` | 23 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/model/Region.java` | 7 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/in/CustomerUseCase.java` | 23 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/in/RegionUseCase.java` | 15 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/out/CustomerRepositoryPort.java` | 20 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/out/RegionRepositoryPort.java` | 16 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/service/CustomerService.java` | 87 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/service/RegionService.java` | 36 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/CustomerController.java` | 63 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/GlobalExceptionHandler.java` | 16 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/RegionController.java` | 33 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/WebMapper.java` | 53 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/dto/CustomerDtos.java` | 42 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerJpaRepository.java` | 11 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerPersistenceAdapter.java` | 40 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerPersistenceMapper.java` | 54 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/RegionJpaRepository.java` | 7 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/RegionPersistenceAdapter.java` | 30 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/entity/CustomerEntity.java` | 97 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/entity/RegionEntity.java` | 42 | 0 |
| nuevo | `customer-service/src/main/resources/application.yml` | 32 | 0 |
| nuevo | `customer-service/src/main/resources/data.sql` | 18 | 0 |
| nuevo | `customer-service/src/main/resources/schema.sql` | 15 | 0 |
| modificado | `pom.xml` | 2 | 0 |
| nuevo | `shopping-service/pom.xml` | 58 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/ShoppingServiceApplication.java` | 16 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/exception/NotFoundException.java` | 10 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Invoice.java` | 30 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/InvoiceItem.java` | 12 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/in/InvoiceUseCase.java` | 21 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/InvoiceRepositoryPort.java` | 18 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java` | 66 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/GlobalExceptionHandler.java` | 16 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/InvoiceController.java` | 52 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/WebMapper.java` | 44 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/dto/InvoiceDtos.java` | 47 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoiceJpaRepository.java` | 7 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceAdapter.java` | 35 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceMapper.java` | 50 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/InvoiceEntity.java` | 109 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/InvoiceItemEntity.java` | 65 | 0 |
| nuevo | `shopping-service/src/main/resources/application.yml` | 32 | 0 |
| nuevo | `shopping-service/src/main/resources/data.sql` | 14 | 0 |
| nuevo | `shopping-service/src/main/resources/schema.sql` | 17 | 0 |

## Código que se modifica

### `pom.xml`

````diff
@@ -21,6 +21,8 @@
 
     <modules>
         <module>product-service</module>
+        <module>customer-service</module>
+        <module>shopping-service</module>
     </modules>
 
     <properties>
````

## Código nuevo

### `customer-service/pom.xml`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>academy.digitallab.onlinestore</groupId>
        <artifactId>youtube-microservices-spring</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>customer-service</artifactId>
    <name>customer-service</name>
    <description>Clientes y regiones (arquitectura hexagonal)</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <!-- Consola web de H2: en Boot 4 vive en su propio módulo -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-h2console</artifactId>
            <scope>runtime</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/CustomerServiceApplication.java`

````java
package academy.digitallab.onlinestore.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Customer Service — clientes y regiones (arquitectura hexagonal).
 */
@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/exception/NotFoundException.java`

````java
package academy.digitallab.onlinestore.customer.domain.exception;

/**
 * Se lanza cuando un cliente o región no existe. Se traduce a HTTP 404.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/model/Customer.java`

````java
package academy.digitallab.onlinestore.customer.domain.model;

/**
 * Modelo de dominio de Cliente. Inmutable (record), sin JPA ni Spring.
 */
public record Customer(
        Long id,
        String firstName,
        String lastName,
        String email,
        String photoUrl,
        Region region,
        String state
) {

    public Customer withId(Long newId) {
        return new Customer(newId, firstName, lastName, email, photoUrl, region, state);
    }

    public Customer withState(String newState) {
        return new Customer(id, firstName, lastName, email, photoUrl, region, newState);
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/model/Region.java`

````java
package academy.digitallab.onlinestore.customer.domain.model;

/**
 * Modelo de dominio de Región (dato de referencia). Inmutable.
 */
public record Region(Long id, String name) {
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/in/CustomerUseCase.java`

````java
package academy.digitallab.onlinestore.customer.domain.port.in;

import academy.digitallab.onlinestore.customer.domain.model.Customer;

import java.util.List;

/**
 * Puerto de entrada: casos de uso de clientes.
 */
public interface CustomerUseCase {

    List<Customer> findAll();

    Customer findById(Long id);

    List<Customer> findByRegion(Long regionId);

    Customer create(Customer customer);

    Customer update(Long id, Customer customer);

    Customer delete(Long id);
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/in/RegionUseCase.java`

````java
package academy.digitallab.onlinestore.customer.domain.port.in;

import academy.digitallab.onlinestore.customer.domain.model.Region;

import java.util.List;

/**
 * Puerto de entrada: consulta de regiones (dato de referencia).
 */
public interface RegionUseCase {

    List<Region> findAll();

    Region findById(Long id);
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/out/CustomerRepositoryPort.java`

````java
package academy.digitallab.onlinestore.customer.domain.port.out;

import academy.digitallab.onlinestore.customer.domain.model.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia de clientes.
 */
public interface CustomerRepositoryPort {

    List<Customer> findAll();

    Optional<Customer> findById(Long id);

    List<Customer> findByRegionId(Long regionId);

    Customer save(Customer customer);
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/port/out/RegionRepositoryPort.java`

````java
package academy.digitallab.onlinestore.customer.domain.port.out;

import academy.digitallab.onlinestore.customer.domain.model.Region;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia/consulta de regiones.
 */
public interface RegionRepositoryPort {

    List<Region> findAll();

    Optional<Region> findById(Long id);
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/service/CustomerService.java`

````java
package academy.digitallab.onlinestore.customer.domain.service;

import academy.digitallab.onlinestore.customer.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.port.in.CustomerUseCase;
import academy.digitallab.onlinestore.customer.domain.port.out.CustomerRepositoryPort;
import academy.digitallab.onlinestore.customer.domain.port.out.RegionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de cliente. Inyección por constructor; depende solo de puertos.
 */
@Service
public class CustomerService implements CustomerUseCase {

    private final CustomerRepositoryPort customerRepository;
    private final RegionRepositoryPort regionRepository;

    public CustomerService(CustomerRepositoryPort customerRepository, RegionRepositoryPort regionRepository) {
        this.customerRepository = customerRepository;
        this.regionRepository = regionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findByRegion(Long regionId) {
        return customerRepository.findByRegionId(regionId);
    }

    @Override
    @Transactional
    public Customer create(Customer customer) {
        if (customer.region() == null || customer.region().id() == null) {
            throw new NotFoundException("Region is required to create a customer");
        }
        regionRepository.findById(customer.region().id())
                .orElseThrow(() -> new NotFoundException("Region not found: " + customer.region().id()));

        Customer toCreate = new Customer(
                null,
                customer.firstName(),
                customer.lastName(),
                customer.email(),
                customer.photoUrl(),
                customer.region(),
                "CREATED");
        return customerRepository.save(toCreate);
    }

    @Override
    @Transactional
    public Customer update(Long id, Customer changes) {
        Customer current = findById(id);
        Customer updated = new Customer(
                current.id(),
                changes.firstName() != null ? changes.firstName() : current.firstName(),
                changes.lastName() != null ? changes.lastName() : current.lastName(),
                changes.email() != null ? changes.email() : current.email(),
                changes.photoUrl() != null ? changes.photoUrl() : current.photoUrl(),
                current.region(),
                current.state());
        return customerRepository.save(updated);
    }

    @Override
    @Transactional
    public Customer delete(Long id) {
        Customer current = findById(id);
        return customerRepository.save(current.withState("DELETED"));
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/domain/service/RegionService.java`

````java
package academy.digitallab.onlinestore.customer.domain.service;

import academy.digitallab.onlinestore.customer.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.customer.domain.model.Region;
import academy.digitallab.onlinestore.customer.domain.port.in.RegionUseCase;
import academy.digitallab.onlinestore.customer.domain.port.out.RegionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de región.
 */
@Service
public class RegionService implements RegionUseCase {

    private final RegionRepositoryPort regionRepository;

    public RegionService(RegionRepositoryPort regionRepository) {
        this.regionRepository = regionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Region> findAll() {
        return regionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Region findById(Long id) {
        return regionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Region not found: " + id));
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/CustomerController.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.port.in.CustomerUseCase;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerRequest;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerResponse;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerUpdateRequest;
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

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerUseCase customerUseCase;
    private final WebMapper mapper;

    public CustomerController(CustomerUseCase customerUseCase, WebMapper mapper) {
        this.customerUseCase = customerUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CustomerResponse> listAll(@RequestParam(required = false) Long regionId) {
        List<Customer> customers = (regionId != null)
                ? customerUseCase.findByRegion(regionId)
                : customerUseCase.findAll();
        return customers.stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id) {
        return mapper.toResponse(customerUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        Customer created = customerUseCase.create(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerUpdateRequest request) {
        return mapper.toResponse(customerUseCase.update(id, mapper.toDomain(request)));
    }

    @DeleteMapping("/{id}")
    public CustomerResponse delete(@PathVariable Long id) {
        return mapper.toResponse(customerUseCase.delete(id));
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/GlobalExceptionHandler.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.customer.domain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/RegionController.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.customer.domain.port.in.RegionUseCase;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.RegionResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/regions")
public class RegionController {

    private final RegionUseCase regionUseCase;
    private final WebMapper mapper;

    public RegionController(RegionUseCase regionUseCase, WebMapper mapper) {
        this.regionUseCase = regionUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<RegionResponse> listAll() {
        return regionUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public RegionResponse getById(@PathVariable Long id) {
        return mapper.toResponse(regionUseCase.findById(id));
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/WebMapper.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.model.Region;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerRequest;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerResponse;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.CustomerUpdateRequest;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto.CustomerDtos.RegionResponse;
import org.springframework.stereotype.Component;

@Component
public class WebMapper {

    public RegionResponse toResponse(Region region) {
        if (region == null) {
            return null;
        }
        return new RegionResponse(region.id(), region.name());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.firstName(),
                customer.lastName(),
                customer.email(),
                customer.photoUrl(),
                toResponse(customer.region()),
                customer.state());
    }

    public Customer toDomain(CustomerRequest request) {
        return new Customer(
                null,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.photoUrl(),
                new Region(request.regionId(), null),
                null);
    }

    public Customer toDomain(CustomerUpdateRequest request) {
        return new Customer(
                null,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.photoUrl(),
                null,
                null);
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/in/web/dto/CustomerDtos.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTOs de cliente y región para la API REST.
 */
public final class CustomerDtos {

    private CustomerDtos() {
    }

    public record RegionResponse(Long id, String name) {
    }

    public record CustomerRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            String photoUrl,
            @NotNull Long regionId) {
    }

    public record CustomerUpdateRequest(
            String firstName,
            String lastName,
            @Email String email,
            String photoUrl) {
    }

    public record CustomerResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String photoUrl,
            RegionResponse region,
            String state) {
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerJpaRepository.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, Long> {

    List<CustomerEntity> findByRegionId(Long regionId);
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.port.out.CustomerRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CustomerPersistenceAdapter implements CustomerRepositoryPort {

    private final CustomerJpaRepository jpaRepository;
    private final CustomerPersistenceMapper mapper;

    public CustomerPersistenceAdapter(CustomerJpaRepository jpaRepository, CustomerPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Customer> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Customer> findByRegionId(Long regionId) {
        return jpaRepository.findByRegionId(regionId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Customer save(Customer customer) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(customer)));
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/CustomerPersistenceMapper.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.model.Region;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity.RegionEntity;
import org.springframework.stereotype.Component;

/**
 * Traduce entre entidades JPA y modelos de dominio.
 */
@Component
public class CustomerPersistenceMapper {

    public Region toDomain(RegionEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Region(entity.getId(), entity.getName());
    }

    public RegionEntity toEntity(Region region) {
        if (region == null) {
            return null;
        }
        return new RegionEntity(region.id(), region.name());
    }

    public Customer toDomain(CustomerEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Customer(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPhotoUrl(),
                toDomain(entity.getRegion()),
                entity.getState());
    }

    public CustomerEntity toEntity(Customer customer) {
        CustomerEntity entity = new CustomerEntity();
        entity.setId(customer.id());
        entity.setFirstName(customer.firstName());
        entity.setLastName(customer.lastName());
        entity.setEmail(customer.email());
        entity.setPhotoUrl(customer.photoUrl());
        entity.setRegion(toEntity(customer.region()));
        entity.setState(customer.state());
        return entity;
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/RegionJpaRepository.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity.RegionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionJpaRepository extends JpaRepository<RegionEntity, Long> {
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/RegionPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.customer.domain.model.Region;
import academy.digitallab.onlinestore.customer.domain.port.out.RegionRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RegionPersistenceAdapter implements RegionRepositoryPort {

    private final RegionJpaRepository jpaRepository;
    private final CustomerPersistenceMapper mapper;

    public RegionPersistenceAdapter(RegionJpaRepository jpaRepository, CustomerPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Region> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Region> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/entity/CustomerEntity.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tbl_customers")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "photo_url")
    private String photoUrl;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "region_id")
    private RegionEntity region;

    private String state;

    public CustomerEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public RegionEntity getRegion() {
        return region;
    }

    public void setRegion(RegionEntity region) {
        this.region = region;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/adapter/out/persistence/entity/RegionEntity.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tbl_regions")
public class RegionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    protected RegionEntity() {
    }

    public RegionEntity(Long id, String name) {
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

### `customer-service/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: customer-service
  datasource:
    url: jdbc:h2:mem:customerdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: none
    open-in-view: false
    show-sql: false
  sql:
    init:
      mode: always

server:
  port: 8092

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      probes:
        enabled: true
````

### `customer-service/src/main/resources/data.sql`

````sql
-- Semillas de regiones y cliente demo. IDs explícitos estables + reinicio de secuencia a 100.
DELETE FROM tbl_customers;
DELETE FROM tbl_regions;

INSERT INTO tbl_regions (id, name) VALUES (1, 'Sudamérica');
INSERT INTO tbl_regions (id, name) VALUES (2, 'Centroamérica');
INSERT INTO tbl_regions (id, name) VALUES (3, 'Norteamérica');
INSERT INTO tbl_regions (id, name) VALUES (4, 'Europa');
INSERT INTO tbl_regions (id, name) VALUES (5, 'Asia');
INSERT INTO tbl_regions (id, name) VALUES (6, 'África');
INSERT INTO tbl_regions (id, name) VALUES (7, 'Oceanía');
INSERT INTO tbl_regions (id, name) VALUES (8, 'Antártida');

INSERT INTO tbl_customers (id, first_name, last_name, email, photo_url, region_id, state)
VALUES (1, 'Andrés', 'Guzmán', 'profesor@bolsadeideas.com', '', 1, 'CREATED');

ALTER TABLE tbl_regions ALTER COLUMN id RESTART WITH 100;
ALTER TABLE tbl_customers ALTER COLUMN id RESTART WITH 100;
````

### `customer-service/src/main/resources/schema.sql`

````sql
-- Esquema de la base de datos
CREATE TABLE IF NOT EXISTS tbl_regions (
    id   BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tbl_customers (
    id         BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name  VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    photo_url  VARCHAR(500),
    region_id  BIGINT REFERENCES tbl_regions (id),
    state      VARCHAR(50)
);
````

### `shopping-service/pom.xml`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>academy.digitallab.onlinestore</groupId>
        <artifactId>youtube-microservices-spring</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>shopping-service</artifactId>
    <name>shopping-service</name>
    <description>Facturación (arquitectura hexagonal)</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <!-- Consola web de H2: en Boot 4 vive en su propio módulo -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-h2console</artifactId>
            <scope>runtime</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/ShoppingServiceApplication.java`

````java
package academy.digitallab.onlinestore.shopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Shopping Service — facturación. Guarda facturas que apuntan a clientes y productos solo por
 * su identificador: todavía no habla con los otros servicios.
 */
@SpringBootApplication
public class ShoppingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingServiceApplication.class, args);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/exception/NotFoundException.java`

````java
package academy.digitallab.onlinestore.shopping.domain.exception;

/**
 * Se lanza cuando una factura no existe. Se traduce a HTTP 404.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Invoice.java`

````java
package academy.digitallab.onlinestore.shopping.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Factura. Del cliente solo guarda {@code customerId}: sus datos viven en customer-service.
 */
public record Invoice(
        Long id,
        String numberInvoice,
        String description,
        Long customerId,
        LocalDate createdAt,
        List<InvoiceItem> items,
        String state
) {

    public Invoice withId(Long newId) {
        return new Invoice(newId, numberInvoice, description, customerId, createdAt, items, state);
    }

    public Invoice withState(String newState) {
        return new Invoice(id, numberInvoice, description, customerId, createdAt, items, newState);
    }

    public Invoice withItems(List<InvoiceItem> newItems) {
        return new Invoice(id, numberInvoice, description, customerId, createdAt, newItems, state);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/InvoiceItem.java`

````java
package academy.digitallab.onlinestore.shopping.domain.model;

/**
 * Ítem de factura. Del producto solo guarda {@code productId}: sus datos viven en product-service.
 */
public record InvoiceItem(
        Long id,
        Double quantity,
        Double price,
        Long productId
) {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/in/InvoiceUseCase.java`

````java
package academy.digitallab.onlinestore.shopping.domain.port.in;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;

import java.util.List;

/**
 * Puerto de entrada: casos de uso de facturación.
 */
public interface InvoiceUseCase {

    List<Invoice> findAll();

    Invoice findById(Long id);

    Invoice create(Invoice invoice);

    Invoice update(Long id, Invoice invoice);

    Invoice delete(Long id);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/InvoiceRepositoryPort.java`

````java
package academy.digitallab.onlinestore.shopping.domain.port.out;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia de facturas.
 */
public interface InvoiceRepositoryPort {

    List<Invoice> findAll();

    Optional<Invoice> findById(Long id);

    Invoice save(Invoice invoice);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java`

````java
package academy.digitallab.onlinestore.shopping.domain.service;

import academy.digitallab.onlinestore.shopping.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import academy.digitallab.onlinestore.shopping.domain.port.out.InvoiceRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de facturación. Depende solo del puerto de persistencia.
 */
@Service
public class InvoiceService implements InvoiceUseCase {

    private final InvoiceRepositoryPort invoiceRepository;

    public InvoiceService(InvoiceRepositoryPort invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    @Override
    @Transactional
    public Invoice create(Invoice invoice) {
        return invoiceRepository.save(invoice.withState("CREATED"));
    }

    @Override
    @Transactional(readOnly = true)
    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
    }

    @Override
    @Transactional
    public Invoice update(Long id, Invoice changes) {
        Invoice current = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
        Invoice updated = new Invoice(
                current.id(),
                changes.numberInvoice() != null ? changes.numberInvoice() : current.numberInvoice(),
                changes.description() != null ? changes.description() : current.description(),
                changes.customerId() != null ? changes.customerId() : current.customerId(),
                current.createdAt(),
                changes.items() != null ? changes.items() : current.items(),
                current.state());
        return invoiceRepository.save(updated);
    }

    @Override
    @Transactional
    public Invoice delete(Long id) {
        Invoice current = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
        return invoiceRepository.save(current.withState("DELETED"));
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/GlobalExceptionHandler.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.shopping.domain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/InvoiceController.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto.InvoiceDtos.InvoiceRequest;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto.InvoiceDtos.InvoiceResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceUseCase invoiceUseCase;
    private final WebMapper mapper;

    public InvoiceController(InvoiceUseCase invoiceUseCase, WebMapper mapper) {
        this.invoiceUseCase = invoiceUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<InvoiceResponse> listAll() {
        return invoiceUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public InvoiceResponse getById(@PathVariable Long id) {
        return mapper.toResponse(invoiceUseCase.findById(id));
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody InvoiceRequest request) {
        Invoice created = invoiceUseCase.create(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @DeleteMapping("/{id}")
    public InvoiceResponse delete(@PathVariable Long id) {
        return mapper.toResponse(invoiceUseCase.delete(id));
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/WebMapper.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto.InvoiceDtos.InvoiceItemResponse;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto.InvoiceDtos.InvoiceRequest;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto.InvoiceDtos.InvoiceResponse;
import org.springframework.stereotype.Component;

@Component
public class WebMapper {

    public Invoice toDomain(InvoiceRequest request) {
        var items = request.items().stream()
                .map(i -> new InvoiceItem(null, i.quantity(), i.price(), i.productId()))
                .toList();
        return new Invoice(
                null,
                request.numberInvoice(),
                request.description(),
                request.customerId(),
                null,
                items,
                null);
    }

    public InvoiceResponse toResponse(Invoice invoice) {
        var items = invoice.items().stream()
                .map(this::toResponse)
                .toList();
        return new InvoiceResponse(
                invoice.id(),
                invoice.numberInvoice(),
                invoice.description(),
                invoice.customerId(),
                invoice.createdAt(),
                items,
                invoice.state());
    }

    private InvoiceItemResponse toResponse(InvoiceItem item) {
        return new InvoiceItemResponse(item.id(), item.productId(), item.quantity(), item.price());
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/dto/InvoiceDtos.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * DTOs de factura para la API REST.
 */
public final class InvoiceDtos {

    private InvoiceDtos() {
    }

    public record InvoiceItemRequest(
            @NotNull Long productId,
            @NotNull Double quantity,
            @NotNull Double price) {
    }

    public record InvoiceRequest(
            String numberInvoice,
            String description,
            @NotNull Long customerId,
            @NotEmpty @Valid List<InvoiceItemRequest> items) {
    }

    public record InvoiceItemResponse(
            Long id,
            Long productId,
            Double quantity,
            Double price) {
    }

    public record InvoiceResponse(
            Long id,
            String numberInvoice,
            String description,
            Long customerId,
            LocalDate createdAt,
            List<InvoiceItemResponse> items,
            String state) {
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoiceJpaRepository.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, Long> {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.port.out.InvoiceRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class InvoicePersistenceAdapter implements InvoiceRepositoryPort {

    private final InvoiceJpaRepository jpaRepository;
    private final InvoicePersistenceMapper mapper;

    public InvoicePersistenceAdapter(InvoiceJpaRepository jpaRepository, InvoicePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Invoice> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Invoice> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Invoice save(Invoice invoice) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(invoice)));
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceMapper.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.InvoiceEntity;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.InvoiceItemEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Traduce entre entidades JPA de factura y modelos de dominio.
 */
@Component
public class InvoicePersistenceMapper {

    public InvoiceItem toDomain(InvoiceItemEntity entity) {
        return new InvoiceItem(entity.getId(), entity.getQuantity(), entity.getPrice(), entity.getProductId());
    }

    public InvoiceItemEntity toEntity(InvoiceItem item) {
        return new InvoiceItemEntity(item.id(), item.quantity(), item.price(), item.productId());
    }

    public Invoice toDomain(InvoiceEntity entity) {
        List<InvoiceItem> items = entity.getItems().stream().map(this::toDomain).toList();
        return new Invoice(
                entity.getId(),
                entity.getNumberInvoice(),
                entity.getDescription(),
                entity.getCustomerId(),
                entity.getCreateAt(),
                items,
                entity.getState());
    }

    public InvoiceEntity toEntity(Invoice invoice) {
        InvoiceEntity entity = new InvoiceEntity();
        entity.setId(invoice.id());
        entity.setNumberInvoice(invoice.numberInvoice());
        entity.setDescription(invoice.description());
        entity.setCustomerId(invoice.customerId());
        entity.setCreateAt(invoice.createdAt());
        entity.setState(invoice.state());
        if (invoice.items() != null) {
            entity.setItems(new java.util.ArrayList<>(invoice.items().stream().map(this::toEntity).toList()));
        }
        return entity;
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/InvoiceEntity.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbl_invoices")
public class InvoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number_invoice")
    private String numberInvoice;

    private String description;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "create_at")
    private LocalDate createAt;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "invoice_id")
    private List<InvoiceItemEntity> items = new ArrayList<>();

    private String state;

    public InvoiceEntity() {
    }

    @PrePersist
    void onCreate() {
        if (createAt == null) {
            createAt = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumberInvoice() {
        return numberInvoice;
    }

    public void setNumberInvoice(String numberInvoice) {
        this.numberInvoice = numberInvoice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public LocalDate getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDate createAt) {
        this.createAt = createAt;
    }

    public List<InvoiceItemEntity> getItems() {
        return items;
    }

    public void setItems(List<InvoiceItemEntity> items) {
        this.items = items;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/InvoiceItemEntity.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tbl_invoice_items")
public class InvoiceItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double quantity;
    private Double price;

    @Column(name = "product_id")
    private Long productId;

    protected InvoiceItemEntity() {
    }

    public InvoiceItemEntity(Long id, Double quantity, Double price, Long productId) {
        this.id = id;
        this.quantity = quantity;
        this.price = price;
        this.productId = productId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}
````

### `shopping-service/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: shopping-service
  datasource:
    url: jdbc:h2:mem:shoppingdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: none
    open-in-view: false
    show-sql: false
  sql:
    init:
      mode: always

server:
  port: 8093

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      probes:
        enabled: true
````

### `shopping-service/src/main/resources/data.sql`

````sql
-- Factura demo. IDs explícitos estables + reinicio de secuencia a 100 (para que las facturas
-- creadas en runtime no colisionen con la semilla).
DELETE FROM tbl_invoice_items;
DELETE FROM tbl_invoices;

INSERT INTO tbl_invoices (id, number_invoice, description, customer_id, create_at, state)
VALUES (1, '0001', 'invoice office items', 1, DATE '2018-09-05', 'CREATED');

INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (1, 1, 1, 1, 178.89);
INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (2, 1, 2, 2, 12.5);
INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (3, 1, 3, 1, 40.06);

ALTER TABLE tbl_invoices ALTER COLUMN id RESTART WITH 100;
ALTER TABLE tbl_invoice_items ALTER COLUMN id RESTART WITH 100;
````

### `shopping-service/src/main/resources/schema.sql`

````sql
-- Esquema de la base de datos
CREATE TABLE IF NOT EXISTS tbl_invoices (
    id             BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    number_invoice VARCHAR(255),
    description    VARCHAR(1000),
    customer_id    BIGINT,
    create_at      DATE,
    state          VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS tbl_invoice_items (
    id         BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    quantity   DOUBLE PRECISION,
    price      DOUBLE PRECISION,
    product_id BIGINT,
    invoice_id BIGINT REFERENCES tbl_invoices (id)
);
````

## Probar

Cada servicio en su terminal:

```bash
./mvnw -pl product-service spring-boot:run
./mvnw -pl customer-service spring-boot:run
./mvnw -pl shopping-service spring-boot:run
```

```bash
curl http://localhost:8092/customers/1
curl http://localhost:8093/invoices/1
```

Resultado esperado: el cliente `Andrés Guzmán` y una factura con `"customerId":1` y tres ítems con `productId` 1, 2 y 3.
La factura no trae el nombre del cliente ni el de los productos.
