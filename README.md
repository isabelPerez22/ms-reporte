# ms-reporte

Microservicio que registra los reportes de los bootcamps. Usa Spring WebFlux y MongoDB reactivo, en el puerto 8085.

## Ejecutar en local

```bash
docker compose up -d
./gradlew bootRun
```

Swagger queda en http://localhost:8085/swagger-ui.html.

| Variable | Valor por defecto | Uso |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:${MONGO_PORT}/reporte_db` | Conexión a MongoDB |
| `MONGO_PORT` | `27017` | Puerto local de MongoDB, para el compose y la conexión por defecto |

### Conflicto con `onclass-mongo`

El contenedor `reporte-mongo` de este compose **no puede correr a la vez que `onclass-mongo`** (el de ms-tecnologia)
en el mismo puerto: ambos usan el 27017. Hay dos opciones:

- Detener el otro: `docker stop onclass-mongo`.
- Usar otro puerto, definiendo `MONGO_PORT` (por ejemplo, `27018`) en la terminal donde se ejecutan el compose y la
  aplicación.

Cada contenedor tiene su propio volumen, así que no comparten datos.

## Tests

```bash
./gradlew clean build
```

Los tests de integración usan Testcontainers, por lo que Docker debe estar en ejecución. El build exige una cobertura
mínima del 80% en `domain` y en `infrastructure`.
