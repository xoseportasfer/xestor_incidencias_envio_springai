# Xestor de incidencias de envio con Spring AI

Proyecto Spring Boot + Spring AI que replica la clasificacion de tickets de logistica del ejemplo en LangChain.

## Requisitos

- Java 21
- Maven 3.9+
- Ollama en ejecucion (`http://localhost:11434`)
- Modelo `mistral` descargado en Ollama

## Entrada de tickets

Configurable con `app.tickets.input-path` en `application.yml`.

Valores soportados:

- `classpath:incidencias.json`
- `classpath:incidencias.csv`
- `file:C:/ruta/a/mis_tickets.json`
- `file:C:/ruta/a/mis_tickets.csv`

Formato JSON:

- array de strings, o
- array de objetos con campo `ticket`

Formato CSV:

- primera columna = texto del ticket
- cabecera opcional `ticket`

## Ejecutar

JSON por defecto:

```bash
mvn spring-boot:run
```

CSV por parametro:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--app.tickets.input-path=classpath:incidencias.csv
```

El programa procesa 10 tickets y muestra:

- punto de fallo
- accion solicitada
- tipo de problema
- gravedad
- resumen del ticket
