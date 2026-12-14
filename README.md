[README.md](https://github.com/user-attachments/files/36345796/README.md)
# Kata 5 – Balanceo de carga dinámico con NGINX y Consul

<!-- Antes de subir este README: sustituye todo lo marcado con TODO y borra estos comentarios. -->

**Rama final evaluable:** `master`

## Objetivo

Usar NGINX como punto de entrada con dos rutas públicas, cada una dirigida a su propio grupo de
réplicas (upstream). Las réplicas se registran en Consul con una comprobación de salud, y NGINX las
descubre mediante registros DNS SRV de Consul. Así, al parar o añadir réplicas, el reparto cambia sin
editar la configuración ni recargar NGINX.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 o superior (solo para compilar fuera de Docker y ejecutar el cliente) |
| Maven | 3.9 o superior |
| Docker y Docker Compose | Docker 24+ con Compose v2 |
| Imágenes | `nginx:1.29-alpine` (≥ 1.27.3), `hashicorp/consul:1.20`, `eclipse-temurin:21-jre-alpine` |

## Compilar y ejecutar

```bash
mvn package
```

```bash
docker compose up -d --build
```

<!-- Si aplicas el Dockerfile multietapa propuesto, el primer paso (mvn package) deja de ser necesario. -->

Interfaz de Consul: http://localhost:8500 · Punto de entrada NGINX: http://localhost:8080

Cliente de prueba (hace 8 peticiones por ruta e indica qué réplica respondió):

```bash
java -cp catalog-client/target/classes software.ulpgc.kata5.client.Main http://localhost:8080 8
```

## Rutas y upstreams

| Ruta pública | Upstream NGINX | Servicio en Consul | Réplicas |
|---|---|---|---|
| `GET /api/v1/books` | `catalog_v1` | `catalog-v1` | `catalog-v1-1`, `catalog-v1-2` (+ `catalog-v1-3` bajo demanda) |
| `GET /api/v2/books` | `catalog_v2` | `catalog-v2` | `catalog-v2-1`, `catalog-v2-2` |

Cada respuesta lleva la cabecera **`X-Node`** con el identificador de la réplica.

Configuración clave de `nginx/nginx.conf`:

```nginx
resolver consul:8600 valid=2s ipv6=off;

upstream catalog_v1 {
    zone catalog_v1 64k;
    server service.consul service=_catalog-v1._tcp resolve;
}
```

Cada réplica se registra al arrancar (`ConsulRegistry`) con un id único, su dirección, su puerto y una
comprobación HTTP en `/health` cada 2 s; se da de baja al apagarse. La comprobación incluye
`?node=<id>`, de modo que si otra réplica hereda la misma IP no se da por sana a la anterior.

## Estructura y clases principales

```text
catalog-service/   Servicio de catálogo (una imagen para todas las réplicas)
  Main.java            Lee NODE_ID, SERVICE_NAME, API_VERSION, PORT y CONSUL_URL
  CatalogServer.java   Servidor HTTP: /health y /api/{version}/books; añade X-Node
  BookCatalog.java     Datos del catálogo
  ConsulRegistry.java  Alta y baja en Consul
catalog-client/    Cliente de prueba: peticiones por ruta y recuento por réplica
nginx/nginx.conf   Upstreams dinámicos con DNS SRV de Consul
docker-compose.yml Consul, NGINX y las réplicas
```

## Verificación

Resultados obtenidos con `docker compose` y el cliente (8 peticiones por ruta):

**1. Reparto inicial**
```text
== /api/v1/books
  catalog-v1-1   4 requests
  catalog-v1-2   4 requests
== /api/v2/books
  catalog-v2-1   4 requests
  catalog-v2-2   4 requests
```
Todas las réplicas devuelven el mismo catálogo. Una ruta inexistente (`/api/v3/books`) devuelve 404.

**2. Baja de una réplica**
```bash
docker compose stop catalog-v1-1
```
Tras unos 8 segundos (comprobación de salud de 2 s + caché DNS de 2 s):
```text
== /api/v1/books
  catalog-v1-2   8 requests
== /api/v2/books
  catalog-v2-1   4 requests
  catalog-v2-2   4 requests
```

**3. Alta de una réplica con NGINX en marcha**
```bash
docker compose --profile extra up -d catalog-v1-3
```
```text
== /api/v1/books
  catalog-v1-2   4 requests
  catalog-v1-3   4 requests
```

**4. Caída abrupta (`docker compose kill catalog-v2-2`)**: la comprobación de salud la marca como
no sana y `/api/v2/books` pasa a atenderse solo por `catalog-v2-1`.

<!-- TODO: repite estas pruebas tú mismo y pega tu salida (o añade un script verify.sh que las haga). -->

## Repeticiones

| Repetición | Rama / etiqueta | Variación |
|---|---|---|
| 1 | `master` | — |
| 2 | `try2` | <!-- TODO: hoy es idéntica salvo el nombre de carpeta; introduce una variación --> |
| 3 | `try3` | <!-- TODO: p. ej. puerto público 8081 u otros ids de réplica --> |

## Vídeo

[Vídeo explicativo](TODO) <!-- máximo 7 minutos -->

## Uso de IA

<!-- TODO: describe con honestidad cómo usaste la IA. -->
