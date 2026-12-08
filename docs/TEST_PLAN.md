# API Test Plan – JSONPlaceholder

| Item | Detail |
|---|---|
| Project | API Testing with REST Assured |
| System under test | JSONPlaceholder – https://jsonplaceholder.typicode.com |
| Version | 1.0 |
| Prepared | December 2026 |

## 1. Introduction
JSONPlaceholder is a free, public practice API that behaves like the back end of a blogging site. It holds posts, comments, albums, photos, todos and users. This plan describes how we test that the API creates, reads, updates and deletes (CRUD) these records correctly, using automated tests written in Java with REST Assured.

## 2. Objectives
1. Confirm every CRUD operation (GET, POST, PUT/PATCH, DELETE) behaves as documented.
2. Validate **status codes**, **response bodies**, **headers** and the **JSON structure (schema)** of every answer.
3. Check basic **performance** (each answer arrives within 5 seconds).
4. Check **error handling** (asking for or changing something that does not exist).
5. Run everything automatically on every code change (CI/CD) and in a Docker container, and produce an Allure report.

## 3. Scope
**In scope**

| Resource | Endpoints tested |
|---|---|
| Posts | `GET /posts`, `GET /posts/{id}`, `GET /posts?userId=`, `POST /posts`, `PUT /posts/{id}`, `PATCH /posts/{id}`, `DELETE /posts/{id}` |
| Comments | `GET /posts/{id}/comments`, `POST /comments`, `DELETE /comments/{id}` |
| Users | `GET /users/{id}` |
| Albums, Todos | `DELETE /albums/{id}`, `DELETE /todos/{id}` |

**Out of scope**
- Load or stress testing (it is a shared public service; hammering it would be unfair to other users).
- Authentication and authorisation – the API has none.
- Checking that data is really saved – JSONPlaceholder **fakes** writes by design (see Risks).

## 4. Test approach
| Type | What we check | How |
|---|---|---|
| Functional | Correct status codes and data for each CRUD call | REST Assured + Hamcrest matchers |
| Contract / schema | Response structure, field names and data types | JSON Schema (draft-04) files in `src/test/resources/schemas` |
| Header | `Content-Type` is `application/json; charset=utf-8` | Shared response specification in `BaseTest` |
| Negative | Missing records return 404; updating a missing record fails | Dedicated negative test cases |
| Data-driven | Same check over several inputs | JUnit 5 `@ParameterizedTest` |
| Performance (basic) | Response time under 5 000 ms | `expectResponseTime(lessThan(5000))` |
| Internationalisation | Accents and emoji survive the round trip | TC-POST-02 |

## 5. Test environment
| Component | Version / tool |
|---|---|
| Language | Java 17 (Eclipse Temurin) |
| Build & dependency management | Apache Maven 3.9 |
| HTTP testing library | REST Assured 5.5.0 (+ json-schema-validator) |
| Test runner | JUnit 5.11 |
| Reporting | Allure 2.29 (allure-junit5, allure-rest-assured, allure-maven) |
| Version control | Git + GitHub |
| CI/CD | GitHub Actions (`.github/workflows/api-tests.yml`) |
| Containerisation | Docker (`maven:3.9-eclipse-temurin-17` base image) |
| Base URL | `https://jsonplaceholder.typicode.com` (override with `-Dbase.url=`) |

## 6. Test cases
| ID | Title | Method & endpoint | Expected result | Priority |
|---|---|---|---|---|
| TC-GET-01 | Get all posts | GET /posts | 200; 100 items; schema valid; JSON header | Critical |
| TC-GET-02 | Get single post | GET /posts/1 | 200; id=1, userId=1; title/body not empty; schema valid | Critical |
| TC-GET-03 | Get posts 1, 50, 100 (data-driven) | GET /posts/{id} | 200; returned id matches; schema valid | Normal |
| TC-GET-04 | Filter by user | GET /posts?userId=1 | 200; 10 items; all userId=1 | Normal |
| TC-GET-05 | Comments of a post | GET /posts/1/comments | 200; 5 items; all postId=1; valid emails; schema valid | Normal |
| TC-GET-06 | Get user with nested data | GET /users/1 | 200; address & company present; schema valid | Normal |
| TC-GET-07 | Missing post | GET /posts/9999 | 404; empty JSON object `{}` | Critical |
| TC-POST-01 | Create post | POST /posts | 201; id=101; fields echoed; schema valid | Critical |
| TC-POST-02 | Create post with special characters | POST /posts | 201; accented text and emoji unchanged | Normal |
| TC-POST-03 | Create comment | POST /comments | 201; id present; fields echoed | Normal |
| TC-PUT-01 | Replace post | PUT /posts/1 | 200; all fields updated; schema valid | Critical |
| TC-PUT-02 | Partially update post | PATCH /posts/1 | 200; title changed; other fields kept | Normal |
| TC-PUT-03 | Update missing post | PUT /posts/9999 | Error status (≥ 400) | Normal |
| TC-DEL-01 | Delete post | DELETE /posts/1 | 200; empty JSON object `{}` | Critical |
| TC-DEL-02 | Delete comment / album / todo (data-driven) | DELETE /comments/1, /albums/1, /todos/1 | 200; empty JSON object `{}` | Normal |

Total: **15 test cases → 19 test executions** (parameterised tests run once per input).

## 7. Entry and exit criteria
**Entry:** the API is reachable over HTTPS; Java 17 and Maven (or Docker) are available; the project builds.
**Exit:** all Critical test cases pass; any failure is investigated and logged; the Allure report is generated and published.

## 8. Risks and assumptions
| Risk | Impact | Mitigation |
|---|---|---|
| JSONPlaceholder fakes writes (nothing is stored; a new post is always id 101) | Cannot verify persistence with a follow-up GET | Validate the API's echo response only; documented as out of scope |
| Public API may be slow or briefly unavailable | False failures | 5 s response limit configurable via `-Dmax.response.ms`; weekly scheduled re-run |
| API behaviour may change over time | Tests break | Schema tests catch structural changes early; failures are visible in the report |
| `PUT` to a missing id returns 500 rather than 404 | Not ideal REST behaviour | Test asserts "any error status (≥ 400)" and notes it as a finding |

## 9. Deliverables
1. This test plan (`docs/TEST_PLAN.md`)
2. Automated test suite (`src/test/java/...`) with JSON schemas
3. Maven project (`pom.xml`)
4. Dockerfile and docker-compose file
5. GitHub Actions pipeline
6. Allure test report (generated per run) and the summary report (`docs/TEST_REPORT.md`)

## 10. Roles and schedule
| Activity | Owner | Duration |
|---|---|---|
| Write test plan | Tester | Day 1 |
| Set up project, dependencies, Git | Tester | Day 1 |
| Write and debug test cases | Tester | Days 2–3 |
| Docker and CI/CD pipeline | Tester | Day 4 |
| Run, report and review | Tester / Lecturer | Day 5 |
