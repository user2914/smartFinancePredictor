# ── Smart Finance Predictor — Deployment Guide ──────────────────────────

## 1. Prerequisites on Server

| Tool | Version |
|------|---------|
| Java | 21 |
| Maven | 3.9+ |
| MySQL | 8.0+ |
| (Optional) Docker | 24+ |

---

## 2. MySQL Setup

Run these once on your MySQL server:

```sql
CREATE DATABASE smart_finance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'sfp_user'@'%' IDENTIFIED BY 'SfpPass@2026';
GRANT ALL PRIVILEGES ON smart_finance_db.* TO 'sfp_user'@'%';
FLUSH PRIVILEGES;
```

Then apply the schema and seed data:
```bash
mysql -u sfp_user -p smart_finance_db < sql/schema.sql
mysql -u sfp_user -p smart_finance_db < sql/seed_data.sql
```

---

## 3. Environment Variables (Recommended for Production)

Set these before running the JAR:

```bash
export DB_URL=jdbc:mysql://localhost:3306/smart_finance_db
export DB_USERNAME=sfp_user
export DB_PASSWORD=SfpPass@2026
export JWT_SECRET=your_very_long_64_char_secret_key_here_change_this_before_deploy!!
export JWT_EXPIRATION_MS=86400000
```

---

## 4. Build the Application

```bash
cd SmartFinancePredictor
mvn clean package -DskipTests
```

This produces:
```
target/SmartFinancePredictor-0.0.1-SNAPSHOT.jar
```

---

## 5. Run the JAR

```bash
java -jar target/SmartFinancePredictor-0.0.1-SNAPSHOT.jar \
  --spring.datasource.url=${DB_URL} \
  --spring.datasource.username=${DB_USERNAME} \
  --spring.datasource.password=${DB_PASSWORD} \
  --app.jwt.secret=${JWT_SECRET} \
  --app.jwt.expiration-ms=${JWT_EXPIRATION_MS} \
  --server.port=8080
```

Application will be live at: **http://localhost:8080**

---

## 6. Docker Deployment (Optional)

### 6.1 Dockerfile

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/SmartFinancePredictor-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 6.2 docker-compose.yml

```yaml
version: '3.9'

services:
  mysql:
    image: mysql:8.0
    container_name: sfp-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: rootpass
      MYSQL_DATABASE: smart_finance_db
      MYSQL_USER: sfp_user
      MYSQL_PASSWORD: SfpPass@2026
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./sql/schema.sql:/docker-entrypoint-initdb.d/01-schema.sql
      - ./sql/seed_data.sql:/docker-entrypoint-initdb.d/02-seed.sql

  app:
    build: .
    container_name: sfp-app
    restart: always
    depends_on:
      - mysql
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/smart_finance_db?useSSL=false&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: sfp_user
      SPRING_DATASOURCE_PASSWORD: SfpPass@2026
      APP_JWT_SECRET: your_very_long_64_char_secret_key_here_change_this_before_deploy!!
      APP_JWT_EXPIRATION_MS: 86400000

volumes:
  mysql_data:
```

### 6.3 Run with Docker Compose

```bash
# Build & start everything
docker-compose up --build -d

# View logs
docker-compose logs -f app

# Stop
docker-compose down
```

---

## 7. Production Checklist

- [ ] Changed `JWT_SECRET` to a strong 64+ character key
- [ ] Disabled `spring.jpa.hibernate.ddl-auto=create` → set to `validate` in production
- [ ] Enabled HTTPS (reverse proxy with Nginx + Let's Encrypt)
- [ ] Set `spring.sql.init.mode=never` after first run
- [ ] Set up MySQL backups (cron job / cloud snapshot)
- [ ] Set `logging.level.com.smartfinance=WARN` in production profile

---

## 8. Nginx Reverse Proxy (Production)

```nginx
server {
    listen 80;
    server_name yourdomain.com;

    location / {
        proxy_pass         http://localhost:8080;
        proxy_set_header   Host $host;
        proxy_set_header   X-Real-IP $remote_addr;
        proxy_set_header   X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header   X-Forwarded-Proto $scheme;
    }
}
```

---

## 9. Health Check

```bash
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP"}
```

---

## 10. Access the Application

| Page | URL |
|------|-----|
| Landing Page | http://localhost:8080/ |
| Login | http://localhost:8080/login.html |
| Register | http://localhost:8080/register.html |
| Dashboard | http://localhost:8080/dashboard.html |
| Income | http://localhost:8080/income.html |
| Expense | http://localhost:8080/expense.html |
| Budget | http://localhost:8080/budget.html |
| Predictions | http://localhost:8080/prediction.html |
| Reports | http://localhost:8080/reports.html |
| API Health | http://localhost:8080/actuator/health |
