# T1 · 9 — Virtual threads

## Objetivo

Activar los virtual threads con una propiedad en los tres servicios y medir la diferencia. `GET /demo/slow` espera un
segundo, como una llamada de red lenta, y solo existe con el perfil `demo`. `scripts/carga/Carga.java` lanza 1.000
peticiones a la vez.

La demo se retira en el primer episodio de la temporada 2.

## Probar

Primero sin virtual threads:

```bash
./mvnw -pl product-service spring-boot:run \
  -Dspring-boot.run.arguments="--spring.profiles.active=local,demo --spring.threads.virtual.enabled=false"
java scripts/carga/Carga.java                      # en otra terminal
```

Después, con virtual threads:

```bash
./mvnw -pl product-service spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local,demo"
java scripts/carga/Carga.java
```

Resultado esperado: con hilos de plataforma tarda unos 5 segundos, porque Tomcat atiende 200 peticiones a la vez. Con
virtual threads baja a menos de 2. En la prueba de esta rama fueron 5,1 s y 1,6 s.
