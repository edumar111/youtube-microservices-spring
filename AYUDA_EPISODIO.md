# T1 · 10 — GraalVM

- Rama base: `t1_episodio_10_base`
- Rama final: `t1_episodio_10_final`

## Objetivo

Compilar `product-service` a un ejecutable nativo que arranca sin JVM. Es una rama lateral que sale del episodio 9: no
forma parte de la línea principal del curso.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_10_base                    # el proyecto al empezar el video
git diff t1_episodio_10_base..t1_episodio_10_final                # todo lo que cambia
git checkout t1_episodio_10_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `product-service/pom.xml` | 15 | 0 |

## Código que se modifica

### `product-service/pom.xml`

````diff
@@ -81,4 +81,19 @@
         </plugins>
     </build>
 
+    <!-- ./mvnw -Pnative -pl product-service native:compile (requiere un JDK de GraalVM 25) -->
+    <profiles>
+        <profile>
+            <id>native</id>
+            <build>
+                <plugins>
+                    <plugin>
+                        <groupId>org.graalvm.buildtools</groupId>
+                        <artifactId>native-maven-plugin</artifactId>
+                    </plugin>
+                </plugins>
+            </build>
+        </profile>
+    </profiles>
+
 </project>
````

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
