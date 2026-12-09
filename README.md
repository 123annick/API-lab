# API Testing with REST Assured

![API Tests](../../actions/workflows/api-tests.yml/badge.svg)

Automated CRUD tests for the [JSONPlaceholder](https://jsonplaceholder.typicode.com/) practice API, written in Java with **REST Assured** and **JUnit 5**, reported with **Allure**, packaged with **Docker**, and run automatically by **GitHub Actions**.

## What is tested
| Operation | Tests | Checks |
|---|---|---|
| GET (read) | 7 cases / 9 runs | status, body values, headers, JSON schema, 404 handling |
| POST (create) | 3 | 201 Created, echoed data, schema, UTF-8 characters |
| PUT / PATCH (update) | 3 | full and partial update, schema, error on missing record |
| DELETE (remove) | 2 cases / 4 runs | 200 OK, empty body |

Every successful response is also checked for `Content-Type: application/json; charset=utf-8` and a response time under 10 seconds.

## Project layout
```
api-testing-rest-assured/
├── pom.xml                         # Maven: dependencies + plugins
├── Dockerfile                      # container that runs the tests
├── docker-compose.yml              # one-command Docker run
├── .github/workflows/api-tests.yml # CI/CD pipeline
├── docs/
│   ├── TEST_PLAN.md                # test plan (deliverable)
│   └── TEST_REPORT.md              # summary report template
└── src/test/
    ├── java/com/lab/api/
    │   ├── base/BaseTest.java      # shared settings and checks
    │   └── tests/                  # Get/Post/Put/Delete test classes
    └── resources/
        ├── schemas/                # JSON Schema files
        └── allure.properties
```

## Run it
**Prerequisites:** Java 17+ and Maven 3.9+ (or just Docker).

```bash
# 1. run all tests
mvn clean test

# 2. open the Allure report in your browser
mvn allure:serve

#    ...or build a static report into target/site/allure-maven-plugin
mvn allure:report

# run one group only
mvn test -Dgroups=get        # get | post | put | delete

# run against another server / change the time limit
mvn test -Dbase.url=https://my-api.example.com -Dmax.response.ms=3000
```

**With Docker (no Java needed):**
```bash
docker compose up --build
# results + report appear in ./target/site/allure-maven-plugin/index.html
```

## CI/CD
Each push or pull request to `main` triggers `.github/workflows/api-tests.yml`, which:
1. runs the tests with Maven on Java 17,
2. builds the Allure report and attaches it to the run (`allure-report` artifact),
3. publishes the report to GitHub Pages (`gh-pages` branch) on pushes to `main`,
4. builds the Docker image and runs the tests inside it.

To view the report online: **Settings → Pages → Source: Deploy from a branch → `gh-pages` / root**, then open `https://<your-user>.github.io/<repo-name>/`.
