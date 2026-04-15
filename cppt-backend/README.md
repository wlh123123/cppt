# cppt-backend

后端工程（Spring Boot + MySQL + Redis + MinIO/OBS），用于将当前前端原型（cppt）迭代为可上线使用的系统。

## 本地启动前置

- JDK 8
- Maven
- MySQL 5.7
- Redis 7.x
- MinIO（可选：也可切换到 OBS）

## 配置

默认配置在 `src/main/resources/application.yml`，请按你的环境修改：

- `spring.datasource.*`
- `spring.redis.*`
- `cppt.storage.*`

## 启动

```bash
mvn -q -DskipTests spring-boot:run
```

启动后健康检查：

- `GET http://localhost:8080/api/health`

Swagger：

- `http://localhost:8080/swagger-ui.html`

