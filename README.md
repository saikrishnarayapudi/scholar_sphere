# ScholarSphere Digital – Content Access Management (Spring Boot microservices)

Java 17 · Spring Boot 3.2.5 · Spring Cloud 2023.0.1 · JWT (jjwt 0.12.5) · H2 · JUnit 5 + AssertJ + Mockito

## Import into STS
`File > Import > Maven > Existing Maven Projects` → select this folder → tick all 7 modules → Finish.
Use a JDK 17 installation in the workspace. After importing, select all seven modules and run
`Maven > Update Project`, then `Project > Clean` to refresh dependencies and Java diagnostics.
If STS still shows errors for deleted files, close and reopen the workspace after cleaning.

## Modules & ports
| Module | Port | Role |
|---|---|---|
| eureka-server | 8761 | Service discovery |
| api-gateway | 8080 | Single entry, JWT check, `lb://` routing, retry on GET |
| auth-service | 8081 | Register / login, issues JWT |
| content-service | 8082 | Catalog + protected content body, calls Usage |
| access-service | 8083 | Entitlements (grants), calls Content |
| usage-service | 8084 | Reading history & stats |
| common-security | – | Shared JwtUtil, JWT filter, RBAC config, error model |

Call chain: **Client → Gateway → Access → Content → Usage**. `/internal/**` endpoints are not routed by the gateway.

## Run order (STS Boot Dashboard or `mvn spring-boot:run -pl <module>`)
1. eureka-server 2. auth-service, content-service, usage-service, access-service 3. api-gateway  
Dashboard: http://localhost:8761

## Demo (all via gateway :8080)
Seed users: `admin/admin123` (ADMIN), `alice/alice123` (SUBSCRIBER). Seed content ids 1–3.
```bash
ADMIN=$(curl -s -X POST localhost:8080/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"admin123"}' | jq -r .token)
ALICE=$(curl -s -X POST localhost:8080/auth/login -H 'Content-Type: application/json' -d '{"username":"alice","password":"alice123"}' | jq -r .token)

curl -H "Authorization: Bearer $ALICE" localhost:8080/api/content                 # catalog (no bodies)
curl -H "Authorization: Bearer $ALICE" localhost:8080/api/access/read/1            # 403 - no entitlement
curl -X POST localhost:8080/api/access/grants -H "Authorization: Bearer $ADMIN" -H 'Content-Type: application/json' \
     -d '{"username":"alice","contentId":1,"validDays":7}'                         # grant
curl -H "Authorization: Bearer $ALICE" localhost:8080/api/access/read/1            # 200, Access->Content->Usage
curl -X POST localhost:8080/api/usage/progress -H "Authorization: Bearer $ALICE" -H 'Content-Type: application/json' \
     -d '{"contentId":1,"page":5,"durationSeconds":120}'
curl -H "Authorization: Bearer $ALICE" localhost:8080/api/usage/history/me
curl -H "Authorization: Bearer $ADMIN" localhost:8080/api/usage/stats/1            # admin only
curl localhost:8080/api/content                                                    # 401 no token
```

## Load balancing demo
Start a 2nd content-service: run config VM/program arg `--server.port=8092`.
Eureka shows `content-service:8082` and `:8092`; repeated reads via the gateway alternate between them (Spring Cloud LoadBalancer, round-robin).

## Security summary
- HS256 JWT, 1h expiry (`jwt.expiration-ms`), secret from `JWT_SECRET` env var (change in production).
- Gateway rejects missing/invalid/expired tokens (401); each service re-validates (defence in depth).
- RBAC: `@PreAuthorize("hasRole('ADMIN')")`; public registration only creates SUBSCRIBER.
- Content bodies only served through Access Service after entitlement check; responses sent `Cache-Control: no-store`, `Content-Disposition: inline`.
- Uniform JSON errors: 400/401/403/404/409/503.

## Tests
`mvn clean verify` – unit (JwtUtil, services w/ Mockito), integration (`@SpringBootTest` + MockMvc, Eureka disabled), consumer contract test (access→content DTO shapes), gateway filter tests.

## Deploy
```bash
mvn clean package -DskipTests
docker compose up --build --scale content-service=2
```
## Database (PostgreSQL / pgAdmin)
All services connect to `jdbc:postgresql://localhost:5433/root` (user `root`, password `admin`).
Override with env vars `DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD`.
Create the database `root` in pgAdmin first if it doesn't exist; tables (`users`, `contents`, `access_grants`, `usage_events`) are created automatically (`ddl-auto: update`).
Tests use in-memory H2 (src/test/resources/application.properties) and never touch PostgreSQL.
