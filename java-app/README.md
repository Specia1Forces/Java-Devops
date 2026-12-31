# Java Application (ShopAPI)

## Description

Backend test task for SHIFT Lab 2022.  
Simple API for an electronics store.  

Spring Boot REST API with an in-memory catalog. The catalog starts empty and
its contents are lost when the application restarts.

## Specification
Swagger specification is available here:
```
http://localhost:8080/swagger-ui/index.html
```

## Build and run

From `java-app`, use JDK 17 and the Maven wrapper:

```sh
./mvnw -B clean package
java -jar target/ShopAPI-0.0.1-SNAPSHOT.jar
```

In PowerShell, use `.\mvnw.cmd -B clean package`.
The build runs the tests without a database. After startup, check the API:

```sh
curl -fsS http://localhost:8080/api/laptops
```

An empty catalog returns `[]`. You can add a product via Swagger UI and read it
back using the ID returned by the API.

## Configuration

To configure the application, use <a href="src/main/resources/application.properties">application.properties</a>
