# Kata 5 – Balanceo de carga dinámico con NGINX y Consul

**Rama final evaluable:** `master`

## Objetivo

Usar NGINX como punto de entrada con dos rutas públicas, cada una dirigida a su propio grupo de
réplicas (upstream). Las réplicas se registran en Consul con una comprobación de salud, y NGINX las
descubre mediante registros DNS SRV de Consul. Así, al parar o añadir réplicas, el reparto cambia sin
editar la configuración ni recargar NGINX.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 o superior (para compilar y ejecutar el cliente) |
| Maven | 3.9 o superior |
| Docker y Docker Compose | Docker 24+ con Compose v2 |
| Imágenes | `nginx:1.29-alpine` (≥ 1.27.3), `hashicorp/consul:1.20`, `eclipse-temurin:21-jre-alpine` |

## Compilar y ejecutar

Docker compila el servicio dentro de la imagen (Dockerfile multietapa), así que basta con:

```bash
docker compose up -d --build
```
```

`mvn package` solo hace falta para compilar el cliente de prueba y ejecutar los tests:

```bash
mvn package
```
```

- Interfaz de Consul: http://localhost:8500
- Punto de entrada NGINX: http://localhost:8080

Cliente de prueba (hace 8 peticiones por ruta e indica qué réplica respondió):

```bash
java -cp catalog-client/target/classes software.ulpgc.kata5.client.Main http://localhost:8080 8
```

Para pararlo todo:

```bash
docker compose --profile extra down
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
comprobación HTTP en `/health` cada 2 s, y se da de baja al apagarse. La comprobación incluye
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
catalog-service/src/test/   CatalogServerTest: 4 tests (libros + X-Node, /health propio, /health de otro nodo, 404)
verify.sh                   Prueba automática de reparto, baja y alta de réplicas
```

## Verificación

**Tests automáticos** (4 tests en `CatalogServerTest`):

```bash
mvn test
```
Resultado: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`

**Prueba de reparto, baja y alta** (con el stack arrancado):

```bash
bash verify.sh
```

Hace tres cosas: reparto inicial, para `catalog-v1-1` y añade `catalog-v1-3`, con NGINX siempre en marcha. Salida obtenida:

```text
### 1. Initial balancing
== /api/v1/books
  #1  catalog-v1-2
  #2  catalog-v1-1
  #3  catalog-v1-2
  #4  catalog-v1-1
  #5  catalog-v1-2
  #6  catalog-v1-1
  summary: {catalog-v1-1=3, catalog-v1-2=3}
== /api/v2/books
  #1  catalog-v2-2
  #2  catalog-v2-1
  #3  catalog-v2-2
  #4  catalog-v2-1
  #5  catalog-v2-2
  #6  catalog-v2-1
  summary: {catalog-v2-1=3, catalog-v2-2=3}
 Container kata5-catalog-v1-1-1 Stopping
 Container kata5-catalog-v1-1-1 Stopped


```

**Caída abrupta:** con `docker compose kill catalog-v2-2`, la comprobación de salud la marca como no sana
y `/api/v2/books` pasa a atenderse solo por `catalog-v2-1`.
## Repeticiones

| Repetición | Rama / etiqueta | Variación |
|---|---|---|
| 1 | `rep1` (rama `master` inicial) | Primera versión: dos rutas, dos upstreams y registro en Consul |
| 2 | `rep2` (rama `try2`) | Misma solución reorganizando la carpeta del proyecto |
| 3 | `rep3` (rama `try3`) | Puerto público de NGINX cambiado a 8081. El cliente se ejecuta con `… Main http://localhost:8081 8` |

## Vídeo

[Vídeo explicativo (máximo 7 minutos)](PEGA_AQUI_EL_ENLACE)

## Uso de IA

He usado la IA para el desarrollo de la kata y su pulido: para corregir los distintos errores
que fueron surgiendo y como revisor para detectar mis fallos durante el desarrollo.