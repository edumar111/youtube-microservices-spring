# T1 · 7 — Testcontainers

## Objetivo

Probar los tres servicios contra un PostgreSQL real que se levanta en Docker solo durante los tests. `@ServiceConnection`
conecta Spring con el contenedor sin escribir URL ni contraseña.

## Probar

```bash
./mvnw clean verify                                # con Docker encendido
./mvnw -pl product-service test                    # solo un servicio
```

Resultado esperado: `BUILD SUCCESS` con 7 tests (3 de Product, 2 de Customer y 2 de Shopping).
