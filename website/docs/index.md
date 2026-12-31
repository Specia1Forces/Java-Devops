---
title: ShopAPI
slug: /
---

ShopAPI — REST API каталога электроники на Java 17 и Spring Boot.
При запуске каталог пуст. Товары хранятся в памяти до перезапуска приложения.

## Запуск

Из корня репозитория в PowerShell:

```powershell
Set-Location java-app
.\mvnw.cmd -B clean package
java -jar .\target\ShopAPI-0.0.1-SNAPSHOT.jar
```

Для Linux используйте `sh ./mvnw -B clean package` и
`java -jar target/ShopAPI-0.0.1-SNAPSHOT.jar` из каталога `java-app/`.

Откройте Swagger UI по адресу `http://localhost:8080/swagger-ui/index.html`.
Запрос `GET http://localhost:8080/api/laptops` сразу после запуска
возвращает `200 OK` и `[]`.

## REST API

| Категория | Базовый путь |
| --- | --- |
| Ноутбуки | `/api/laptops` |
| ПК | `/api/pcs` |
| Мониторы | `/api/monitors` |
| Жёсткие диски | `/api/hdds` |

Для каждого пути `GET` возвращает список, `GET /{id}` — товар,
`POST /add` создаёт товар, а `PUT /{id}` обновляет его.
ID нового товара назначает сервер. Запрос отсутствующего товара
возвращает `404`.

## CI/CD

Push в `master` публикует документацию на GitHub Pages.
Push тега вида `v1.0.0` создаёт релиз в GitHub Releases с заметками
по коммитам после проверки JAR. Заглушки `dev`, `test` и `prod`
выводят версию сборки из артефакта GitHub Actions.
