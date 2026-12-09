# Test Plan – JSONPlaceholder API Test Automation

## 1. Introduction

What is being tested and why this document exists. A test plan is the "game plan" for testing: what we test, how, who does it, when, and when we stop.

This plan describes how the JSONPlaceholder REST API will be tested with automated API tests written in Java with REST Assured, so that creating, reading, updating and deleting data (CRUD) works as a client application expects, and requests for data that does not exist are answered with the right error. The automated tests, JSON schemas, defect log and reports will be produced during the test cycle and kept in the project repository.

| Item | Detail | Meaning |
| --- | --- | --- |
| Purpose | Describe the scope, approach, resources, schedule and exit rules for automated API testing of JSONPlaceholder | Why we are testing |
| Application under test (AUT) | JSONPlaceholder – https://jsonplaceholder.typicode.com/ (free public practice REST API with posts, comments, albums, photos, todos and users; write requests are simulated and nothing is really saved) | The API being tested |
| Source of requirements | Lab brief "API Testing with REST Assured": test cases for GET, POST, PUT and DELETE; validate status codes, response bodies, headers and JSON schema; Allure reports; Git/GitHub, GitHub Actions CI/CD and Docker | Where the rules we test against come from |
| Repository | https://github.com/123annick/API-lab | Where the tests, schemas and evidence will be kept |

## 2. Test Objectives

The goals of testing – what we want to prove works.

| Objective | Detail | Meaning |
| --- | --- | --- |
| Functional | Confirm a client can list and read posts, comments and users, filter posts by user, create a post and a comment, replace and partially update a post, and delete posts, comments, albums and todos | Does each operation do what it should? |
| Validation | Confirm each request returns the correct status code (200, 201, 404) and that requests for records that do not exist are rejected with an error status | Does the API answer wrong requests correctly? |
| Data correctness | Confirm response bodies hold the expected values and counts (100 posts, 10 posts per user, 5 comments per post), that sent data is echoed back unchanged (including accented characters and emoji), and that every response matches its JSON schema | Is the data right and in the right shape? |
| Headers and performance | Confirm every JSON response carries `Content-Type: application/json; charset=utf-8` and arrives within 10 seconds (configurable) | Is the answer labelled correctly and fast enough? |
| Automation | Build a maintainable REST Assured framework (shared request/response specifications, data-driven tests, JSON schema files), run it in Docker and on every commit in a CI pipeline, and publish an Allure report with each request and response attached, and notify the team of every result by email and Slack | Can the checks be repeated quickly and reliably? |
| Business goal | Give confidence that applications built on the API can rely on its data and behaviour, and give clear information to decide on release | Why this matters to API users |

## 3. Scope

The boundary of testing – what we WILL test (in scope) and what we will NOT test (out of scope).

**In scope**

- Read (GET): list of posts, single post, posts filtered by user, comments of a post, single user with nested address and company, missing post
- Create (POST): new post, post with special and non-English characters, new comment
- Update (PUT / PATCH): full replacement of a post, partial update of a post, update of a missing post
- Delete (DELETE): post, comment, album and todo
- Validation of status codes, response bodies, headers and JSON schema; basic response-time check
- Test automation of all cases, execution in Docker, CI pipeline and Allure reporting

**Out of scope**

- Load, stress and soak testing
- Security and penetration testing; authentication and authorisation (the API has none)
- Checking that data is really saved (the API simulates writes by design)
- Photos and albums beyond the DELETE check; the user interface of any client application
- Manual test execution

Reason: these are not required by the lab brief, are not supported by a practice API, or would put unfair load on a shared public service.

## 4. Test Coverage

The parts of the API that will be tested, taken from the operations in the lab brief.

| Suite | Area of the API | What will be covered |
| --- | --- | --- |
| GET | Posts, comments, users | `GET /posts` (all 100 posts), `GET /posts/{id}` for the first, a middle and the last post, `GET /posts?userId=1`, `GET /posts/1/comments`, `GET /users/1`, `GET /posts/9999` (404) |
| POST | Posts, comments | `POST /posts` with normal data and with special characters, `POST /comments` – 201 Created, data echoed back, new id assigned |
| PUT / PATCH | Posts | `PUT /posts/1` (full replacement), `PATCH /posts/1` (title only, other fields kept), `PUT /posts/9999` (error) |
| DELETE | Posts, comments, albums, todos | `DELETE /posts/1`, `/comments/1`, `/albums/1`, `/todos/1` – 200 OK with an empty body |
| All suites | Every successful response | Status code, body values, `Content-Type` header, response time under 10 s; JSON schema for posts, post lists, comment lists and users |

Coverage will be tracked during test design: every operation in the lab brief (GET, POST, PUT, DELETE) and every validation type (status code, body, header, schema) will be covered by at least one automated test.

## 5. Test Approach / Strategy

HOW we will test – the levels, kinds of tests and methods used.

| Area | Approach | Meaning |
| --- | --- | --- |
| Test levels | System testing of the whole API through its HTTP interface (API-level testing, no user interface) | How big a piece is tested at once. Here: the whole API, the way a client program uses it |
| Test types | Functional (positive and negative), status-code validation, response-body validation, header validation, contract testing with JSON schema, basic performance (response time), character-encoding check, automated regression | The kinds of checks: does it work, does it reject bad requests, is the data right and in the right shape |
| Techniques | Black-box requirement-based testing (at least one test per operation); equivalence partitioning for record ids (existing id vs. non-existent id); boundary values for post ids (first post 1, middle post 50, last post 100, far outside the range 9999); data-driven tests for repeated checks over several ids or resources | Equivalence partitioning: one test per group of similar inputs. Boundary values: testing at the edges, where bugs hide |
| Automation | Java 17, Maven, REST Assured and JUnit 5. A shared base class holds the base URL, a request specification (JSON in and out, Allure filter) and a response specification (JSON header, response time). Each CRUD operation has its own test class. Tests use the readable given / when / then style. Data-driven tests use JUnit 5 parameterised tests. Every test is independent, so they can run in any order. One untimed warm-up request and a reused HTTP connection keep the response-time checks fair | A program repeats the checks quickly; shared specifications keep the code short and easy to change |
| Assertions | Exact expected values with Hamcrest matchers (status code, field values, list sizes, every item in a list); JSON schema validation against schema files kept in the project | A test that cannot pass on the wrong answer |
| Test suites | Tests are tagged by operation (get, post, put, delete) so each group can be run alone; Critical-severity tests form the smoke check; the full set is the regression suite run in CI | Groups of tests run for different purposes |
| Configuration | Base URL and the response-time limit (default 10 seconds) have default values in one place and can be overridden from the command line (`-Dbase.url`, `-Dmax.response.ms`) | The same tests run on a laptop, in Docker and in CI |
| Containers and CI | The tests run in a Docker container built from a Maven + Java 17 image. A GitHub Actions pipeline runs the suite on every push and pull request, on demand and weekly, builds the Allure report, keeps it as a download, publishes it to GitHub Pages, runs the tests again inside Docker, and sends the result by email and to a Slack channel, naming every failed test with a plain-English reason | The same environment everywhere, and results on every change |
| Reporting | Allure: tests grouped by epic, feature and story; severity; description; full request and response attached to every test | Clear results for engineers and non-technical readers |

### Risk analysis

Which problems in the API would hurt its users most, so we know what to test first and most carefully. Each risk is rated by how much harm it would do if it reached applications using the API.

| Risk level | What could go wrong in the API | Why it matters | How testing responds |
| --- | --- | --- | --- |
| High | A request returns the wrong status code; a read returns the wrong record; the response structure changes (field renamed, removed or wrong type) | Client applications break or show wrong data to their users | Tested first and in most detail; Critical severity; schema validation on every main response; part of the suite that runs on every change |
| Medium | Create or update does not echo the data correctly; filtering returns records of another user; wrong `Content-Type` header | Clients may save or display wrong data, but the problem is visible | Covered by body and header checks on every response |
| Low | Slower answers than usual; special characters returned incorrectly | Poor experience, but data is not lost | Response-time limit and a character-encoding test |

### Project risks and mitigations

| Risk | Mitigation |
| --- | --- |
| The public API is slow or unavailable | Response-time limit of 10 seconds (configurable), an untimed warm-up request and connection reuse; re-run once before logging a defect; weekly scheduled CI run |
| JSONPlaceholder simulates writes, so a created post cannot be read back | Validate the answer the API gives; documented as out of scope |
| The API's data or behaviour changes over time | Schema tests catch structural changes early; failures are visible in the report |
| Library or tool versions change and break the build | All versions pinned in `pom.xml` and the Docker base image |
| Limited time to cover framework, containers and CI | Risk-based order: GET and POST first; reuse shared specifications |

## 6. Resources & Roles

WHO does what in the testing team.

| Role | Responsibilities | Meaning |
| --- | --- | --- |
| Test lead | Planning, estimation, monitoring, reporting; reviews this plan | Plans and organises the testing |
| QA automation engineer | Test design, REST Assured framework, automated tests, JSON schemas, Docker, CI pipeline, Allure report, defect logging and retesting | Builds and runs the automated checks |
| Development team | Fixes defects in the API and triages them with QA | Builds the API and fixes bugs |
| Product owner | Reviews scope, prioritises defects, accepts the final report | Decides what the API must do and accepts the result |

### Communication

How the team will share progress, results and problems.

| Channel | Used for | Meaning |
| --- | --- | --- |
| Slack | Day-to-day updates and questions; automatic pass/fail message from the CI pipeline after every run, listing each failed test and why it failed; raising a blocking issue or a paused test run | Fast, informal messages for the team |
| GitHub | Pass/fail result of every CI run (Actions tab and status badge), published Allure report, defect log | Where the automatic results and evidence are kept |
| Email | Automatic result email from the CI pipeline after every run: totals, each failed test with a plain-English reason, and links to the pipeline run and the Allure report | A record of every run that reaches people outside Slack |

## 7. Test Environment & Test Data

WHERE testing happens – the computer, tools, API address and example data used.

| Item | Detail | Meaning |
| --- | --- | --- |
| Hardware / OS | Windows 11 laptop for local runs; Linux (Ubuntu) runners for the CI pipeline; Linux containers in Docker | The computer and its operating system |
| Java and build | Java 17 (Eclipse Temurin) and Maven 3.9 or later, locally, in CI and in Docker | The tools that compile and run the tests |
| HTTP client | REST Assured sends the requests; no browser is needed. Postman is used for exploring endpoints by hand during test design | The program that talks to the API |
| Network / URL | Public internet over HTTPS; https://jsonplaceholder.typicode.com/ | The internet connection and web address |
| Test data | The API's own fixed data set (100 posts, 500 comments, 10 users, 100 albums, 200 todos); existing ids (1, 50, 100) and a non-existent id (9999); request bodies for new and updated posts and comments, including accented characters and emoji. The full data per test is defined during test design | The example information sent to and expected from the API |
| Data reset | The API does not keep any change, so every test starts from the same data and tests do not affect each other | Tests do not affect each other |

## 8. Tools

The software used to organise and carry out the testing.

- **Automation:** Java 17, Maven, REST Assured, REST Assured JSON Schema Validator, JUnit 5, Hamcrest, Jackson
- **Reporting:** Allure Report (allure-junit5, allure-rest-assured, allure-maven)
- **Containers and CI:** Docker, Docker Compose, GitHub Actions, GitHub Pages, Slack incoming webhook and Gmail SMTP for notifications
- **Defect log:** a defect file kept in the repository
- **Supporting tools:** VS Code, Git and GitHub, Postman for manual exploration, screenshots for evidence

## 9. Schedule & Estimation (Sprints)

WHEN each activity happens and how long it should take. Estimation is a careful guess of the time needed; a sprint is a short, fixed block of work time (here, one week).

Testing is planned in three one-week sprints, starting once this plan is approved. Work is sized in story points (1 = very small, 8 = large).

| Sprint | Sprint goal | Work in the sprint | Story points |
| --- | --- | --- | --- |
| Sprint 1 | Build the framework and read tests | Project set-up with Maven, dependencies, shared request and response specifications, Allure set-up, exploring the endpoints in Postman, GET tests, JSON schema files | 13 |
| Sprint 2 | Create, update and delete tests | POST, PUT/PATCH and DELETE tests, negative and boundary cases, data-driven tests, defect logging with evidence, local reports | 8 |
| Sprint 3 | Containers, CI and reporting | Git history and GitHub repository, Docker set-up, GitHub Actions pipeline with report publishing, stabilising tests, retesting fixed defects, test summary report | 8 |
| **Total** |  |  | **29** |

Estimation method: each piece of work is sized in story points relative to the others. Sprint 1 is the largest because everything else builds on the framework. Containers and CI include set-up and stabilisation, and retesting depends on when fixes are delivered, so Sprint 3 can move.

## 10. Entry, Pause & Exit Criteria

The rules for when testing can START, when it should PAUSE and RESUME, and when it is FINISHED.

**Entry criteria – testing can start when:**

- This test plan is approved
- The lab brief requirements are available and understood
- The API URL is reachable over HTTPS
- The tools are installed: Java 17, Maven, Git and Docker

**Pause testing when:** the API is down, or a blocking problem stops a whole area (for example, every request times out, so every test fails at its first step). The team is told on Slack.

**Resume testing when:** the API is back, or the blocking problem is solved and the Critical (smoke) tests pass again. The team is told on Slack.

**Communication:** Slack

**Exit criteria – testing is complete when:**

- All tests pass locally, in Docker and in the CI pipeline
- Every operation and validation type in section 4 is covered by at least one automated test
- Every failing test is either fixed or logged as a defect
- No Critical or High severity defect is open without a decision from the product owner
- The Allure report is published and the test summary report is complete

## 11. Defect Management

How bugs are recorded, followed up and closed. A defect (bug) is something that does not work as it should.

**Bug life cycle – the stages a bug goes through:**

1. **New** – a test fails; it is re-run once to rule out a network problem, then logged with the request (method, URL, body), expected and actual result (status code and response), severity, priority, environment and evidence (the Allure request/response attachment)
2. **Assigned** – the defect is confirmed and given to a developer
3. **In Progress / Fixed** – the developer works on it and fixes it
4. **Retest** – the tester runs the automated test again
5. **Closed** – the fix works; or **Reopened** if it does not

While a defect is open, its test is marked and linked to the defect, so it is visible in the report without hiding new failures in the pipeline.

| Severity – how BAD the problem is | Meaning |
| --- | --- |
| Critical | Wrong data returned or an operation fails completely with no workaround (e.g. GET returns the wrong record, POST fails) |
| High | A main operation behaves incorrectly (wrong status code, schema broken, record not found when it exists) |
| Medium | A rule is broken but a workaround exists (e.g. 500 instead of 404 for a missing record, wrong header) |
| Low | Cosmetic issue or slower response than expected; no data affected |

| Priority – how SOON it should be fixed | Meaning |
| --- | --- |
| Highest | Fix immediately |
| High | Fix before release |
| Medium | Fix in the next release |
| Low | Fix when possible |

## 12. Deliverables, Monitoring & Approvals

The documents produced, how progress is checked, and who signs the plan off.

| When | Deliverable |
| --- | --- |
| Before testing | Test plan (this document) |
| During testing | Automation source code (Maven project, base class, test classes), JSON schema files, Dockerfile and Docker Compose file, GitHub Actions pipeline with email and Slack notifications; defect log with evidence |
| After testing | Published Allure report (GitHub Pages and CI download); README explaining how to set up and run the tests; test summary report |

**Monitoring & control** – checking progress against the plan and fixing course when it goes off track. The CI pipeline runs on every change, shows its result on GitHub and sends it by email and to Slack, naming each failed test and why it failed; the Allure report shows passed, failed and broken tests per feature. Progress is compared with the sprint plan at the end of each sprint; if testing falls behind, the high-risk areas (GET and POST) are done first or the plan is adjusted with the product owner.

### Approvals

| Role | Signature | Date |
| --- | --- | --- |
| Prepared by: QA Engineer |  |  |
| Reviewed by: Test Lead |  |  |
| Approved by: Product Owner |  |  |

## 13. Glossary

Short meanings of the testing words used in this plan.

| Term | Meaning |
| --- | --- |
| API | Application Programming Interface: the way one program asks another for data, like a waiter between a customer and a kitchen |
| Allure report | An HTML test report showing results, steps, severity and the request and response of each test |
| Assertion | A check that compares the actual result with the expected result |
| Black-box testing | Testing like a user of the API, without looking inside its code |
| Boundary value | A value at the edge of what is allowed, e.g. the first and last post id |
| CI (Continuous Integration) | Running the tests automatically every time code is changed |
| CRUD | Create, Read, Update, Delete – the four basic data operations (POST, GET, PUT/PATCH, DELETE) |
| Data-driven test | One test that runs once for each value in a list |
| Defect / Bug | Something that does not work the way it should |
| Docker container | A small, isolated package that runs software the same way on any computer |
| Endpoint | One address on the API, e.g. `/posts/1` |
| Entry / Exit criteria | Conditions to start testing / rules that say testing is finished |
| Equivalence partitioning | Grouping similar inputs and testing one from each group |
| Header | A label sent with a request or response, e.g. `Content-Type` says what kind of data is inside |
| HTTP status code | A three-digit result number: 200 OK, 201 Created, 404 Not Found, 500 Server Error |
| JSON | The text format the API uses for data |
| JSON schema | A blueprint describing which fields a JSON response must have and their types |
| JUnit 5 | The test framework that finds, runs and reports the tests |
| Maven | The build tool that downloads libraries and runs the tests |
| Regression testing | Re-running tests after a change to make sure nothing else broke |
| REST Assured | A Java library for sending HTTP requests and checking responses in a readable given / when / then style |
| Severity / Priority | How bad a bug is / how soon it should be fixed |
| Smoke test | A quick check that the most important functions work before deeper testing |
| Sprint | A short, fixed block of work time with a clear goal |
| Test case / Test data | A check with its expected result / the example values used in it |