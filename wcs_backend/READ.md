# WCS Backend

`wcs_backend` is the Spring Boot backend foundation for the WCS frontend/backend separation migration.

## Modules

- `wcs_base`: shared backend capabilities, including 4 Oracle datasource beans, transaction managers, common API response models, legacy SQL/JDBC/Hibernate adapter entry points, user context, and trace id helpers.
- `wcs_web`: REST API module for `wcs_frontend`, including Spring MVC, Spring Security + JWT, Swagger UI, transaction logging, global errors, and sample smoke APIs.
- `wcs_batch`: reserved Spring Boot batch module. Existing WCS batch jobs are not migrated yet.

## Runtime

- JDK: 21
- Spring Boot: 3.4.x
- Build: Maven
- Database: Oracle 19c through `ojdbc11`
- Logging: Log4j2

Use a JDK 21 `JAVA_HOME` before building:

```powershell
$env:JAVA_HOME='D:\software\jdk21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd D:\IdeaProjects\worldline\wcs_codex\wcs_backend
mvn clean verify
```

Run the web module:

```powershell
mvn -pl wcs_web spring-boot:run
```

Swagger UI is available in dev/test at:

```text
http://localhost:8088/swagger-ui.html
```

### External frontend (same origin, not packaged in the JAR)

Set `WCS_FRONTEND_DIR` to a directory containing a production `dist` (for example `/home/wcs/wcs-frontend` symlink on the Linux host). `wcs_web` serves those files on the same port as the API. See `docs/migration/deploy-dev-single.md`.

## Configuration

Profiles:

- `dev`: default local development profile.
- `test`: test profile used by automated context and API smoke tests.
- `prod`: production profile; required secrets and database settings must come from environment variables.

Required production environment variables:

```text
WCS_DB_PRIMARY_URL
WCS_DB_PRIMARY_USERNAME
WCS_DB_PRIMARY_PASSWORD
WCS_DB_ARCHIVE_URL
WCS_DB_ARCHIVE_USERNAME
WCS_DB_ARCHIVE_PASSWORD
WCS_DB_MD_URL
WCS_DB_MD_USERNAME
WCS_DB_MD_PASSWORD
WCS_DB_MD_ARCHIVE_URL
WCS_DB_MD_ARCHIVE_USERNAME
WCS_DB_MD_ARCHIVE_PASSWORD
WCS_JWT_SECRET
WCS_BOOTSTRAP_ADMIN_USER_ID
WCS_BOOTSTRAP_ADMIN_USERNAME
WCS_BOOTSTRAP_ADMIN_PASSWORD
```

Do not copy credentials from the old WCS XML files into this repository.

## Legacy Migration Rules

- Move old `entity`, `.hbm.xml`, `service`, `handler`, `helper`, configuration resources, and utility classes into `wcs_base` in small functional slices.
- Keep table names, SQL behavior, and business rules unchanged unless a migration story explicitly requires a change.
- Do not migrate JSP pages. Convert old `WebAction` capabilities into REST controllers under `wcs_web`.
- Replace page concepts such as `request()`, `setTransientVar()`, forwards, and JSP view names with explicit request/response DTOs.
- Use the legacy adapter classes in `com.worldline.wcs.base.legacy` as the compatibility boundary while moving code. Extend them only when an actual migrated class needs the old behavior.
- Keep `wcs_batch` as an empty reserved module until batch migration starts.

## Current Smoke APIs

Login:

```http
POST /api/auth/login
Content-Type: application/json

{"username":"admin","password":"admin"}
```

Authenticated read:

```http
GET /api/demo/read
Authorization: Bearer <token>
```

Authenticated write:

```http
POST /api/demo/write
Authorization: Bearer <token>
Content-Type: application/json

{"businessKey":"CASE-001","memo":"migration smoke"}
```
