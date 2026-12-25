# T1 · 10 — GraalVM

## Objetivo

Compilar `product-service` a un ejecutable nativo que arranca sin JVM. Es una rama lateral que sale del episodio 9: no
forma parte de la línea principal del curso.

## Probar

Hace falta un JDK de GraalVM 25 en `JAVA_HOME` y unos 6 GB de memoria libre. Con 4 hilos tarda unos 6 minutos:

```bash
export NATIVE_IMAGE_OPTIONS="-J-Xmx7g --parallelism=4"
./mvnw -Pnative -pl product-service -DskipTests clean native:compile

./product-service/target/product-service        # arranca en el puerto 8091
curl localhost:8091/products
```

Para comparar con la JVM, el mismo comando deja también el JAR:

```bash
java -jar product-service/target/product-service-0.0.1-SNAPSHOT.jar
```

Medido en un Mac con Apple Silicon y H2 en memoria:

| | JAR | Nativo |
| --- | ---: | ---: |
| Arranque | 1,79 s | 0,11 s |
| Memoria tras arrancar | 373 MB | 156 MB |
| Tamaño en disco | 56 MB, más el JDK | 187 MB |

Qué mirar:

- Los endpoints responden igual en los dos: 200, 201, 400 y 404.
- Los beans con `@Profile` se deciden al compilar. Con `SPRING_PROFILES_ACTIVE=demo`, el nativo responde 404 en
  `/demo/slow` porque se compiló sin ese perfil.
- El ejecutable solo sirve para el sistema y la arquitectura donde se compila.
