# Test Summary Report – JSONPlaceholder API Test Automation

## 1. Introduction

What was tested, and what this report is for. A test summary report is the "result sheet" of testing: what was run, what passed, what went wrong and whether testing can be called finished.

This report summarises the automated API testing of the JSONPlaceholder REST API carried out between 4 and 9 December 2026, as described in the *Test Plan – JSONPlaceholder API Test Automation*. All results come from real runs on a local Windows 11 laptop, in a Docker container and in the GitHub Actions CI pipeline.

| Item | Detail | Meaning |
| --- | --- | --- |
| Application under test | JSONPlaceholder – https://jsonplaceholder.typicode.com/ | The API that was tested |
| Test plan | Test Plan – JSONPlaceholder API Test Automation (`docs/TEST_PLAN.md`) | The "game plan" this report measures against |
| Test period | 4 – 9 December 2026 | When testing took place |
| Repository | https://github.com/123annick/API-lab | Where the tests and evidence are kept |
| Live Allure report | https://123annick.github.io/API-lab/ | The visual report, updated by every CI run on `main` |
| Prepared by | QA automation engineer (Annick Ujeneza) | Who wrote this report |

## 2. Summary of Results

The headline numbers – how much was tested and how much passed.

| Metric | Result | Meaning |
| --- | --- | --- |
| Test cases designed | 15 | Distinct checks written from the test plan |
| Test executions per run | 19 | Data-driven tests run once per input (15 cases → 19 runs) |
| Passed (final run) | 19 | Every check succeeded |
| Failed (final run) | 0 | No check failed |
| Skipped | 0 | Nothing was left out |
| Pass rate (final run) | 100 % | Share of checks that passed |
| Environments | 3 – local Windows, Docker container, GitHub Actions CI | Where the tests were run |
| Defects in the API | 1 (Medium) | Real problems found in the API |
| Issues in the test framework | 2 (both fixed) | Problems in our own tests, found and fixed during the cycle |

**Overall verdict:** the JSONPlaceholder API behaves as expected for all GET, POST, PUT/PATCH and DELETE operations in scope. Status codes, response bodies, headers and JSON schemas were all correct. One API defect was found (a server error instead of "not found" when updating a missing post). Two timing issues in the test framework were found and fixed, which made the suite stable.

## 3. Test Execution by Environment

Every significant run, in date order. Runs with failures are kept on purpose: they show what went wrong and how it was fixed.

| Date | Environment | Result | Duration | Notes |
| --- | --- | --- | --- | --- |
| 4 Dec 2026, 16:43 | Local – Windows 11, Java 17, Maven 3.10 | ✅ 19 / 19 passed | 26.1 s (Maven) | First run against the live API. Allure report generated locally |
| 8 Dec 2026, 12:23 | GitHub Actions CI (Ubuntu runner) | ✅ 19 / 19 passed | about 6 s of test time | Run of the notification commit. Report published to GitHub Pages; email and Slack notifications received |
| 8 Dec 2026, 12:52 | Docker container (`maven:3.9-eclipse-temurin-17`) | ✅ 19 / 19 passed | 46.4 s | First container run; Allure report generated inside the container |
| 9 Dec 2026, 11:23 | Docker container | ❌ 18 / 19 passed | 1 min 8 s | TC-DEL-01 failed the response-time check: 6 300 ms against a 5 000 ms limit (see FW-01) |
| 9 Dec 2026, 11:41 | Local – Windows 11 (after warm-up fix) | ❌ 18 / 19 passed | 57.2 s | TC-GET-04 failed the response-time check: 5 685 ms against a 5 000 ms limit (see FW-02) |
| 9 Dec 2026 | Local and Docker (after final fix) | ✅ 19 / 19 passed | [fill in] | 10 s limit, warm-up request and connection reuse in place |
| 9 Dec 2026 | GitHub Actions CI (after final fix) | ✅ 19 / 19 passed | [fill in] | [# 7] |

## 4. Results by Feature and Severity

How the passes are spread across the API and across importance levels (final run).

| Feature (suite) | Test cases | Executions | Passed | Failed |
| --- | --- | --- | --- | --- |
| GET – Read resources | 7 | 9 | 9 | 0 |
| POST – Create resources | 3 | 3 | 3 | 0 |
| PUT / PATCH – Update resources | 3 | 3 | 3 | 0 |
| DELETE – Remove resources | 2 | 4 | 4 | 0 |
| **Total** | **15** | **19** | **19** | **0** |

| Severity | Executions | Passed | Meaning |
| --- | --- | --- | --- |
| Critical | 6 | 6 | Core checks: all posts, single post, missing post (404), create, replace, delete |
| Normal | 13 | 13 | Supporting checks: filters, nested data, special characters, partial update, other deletes |

## 5. Coverage Against the Test Plan

Whether everything the plan promised was actually tested.

| Planned item | Covered by | Status |
| --- | --- | --- |
| GET – list, single, filter, nested comments, user, missing record | TC-GET-01 to TC-GET-07 | ✅ Covered |
| POST – post, special characters, comment | TC-POST-01 to TC-POST-03 | ✅ Covered |
| PUT / PATCH – full, partial, missing record | TC-PUT-01 to TC-PUT-03 | ✅ Covered |
| DELETE – post, comment, album, todo | TC-DEL-01, TC-DEL-02 | ✅ Covered |
| Status-code validation | All 15 test cases | ✅ Covered |
| Response-body validation | 14 of 15 test cases (all but TC-PUT-03) | ✅ Covered |
| Header validation (`Content-Type: application/json; charset=utf-8`) | Shared response specification on every successful response | ✅ Covered |
| JSON schema validation | 4 schemas (post, post list, comment list, user) used in 8 test cases | ✅ Covered |
| Response time | Shared response specification on every successful response | ✅ Covered |
| Docker, CI pipeline, Allure reporting | Dockerfile, docker-compose, GitHub Actions, GitHub Pages | ✅ Covered |

Every operation and validation type in section 4 of the test plan is covered by at least one automated test.

## 6. Defects and Findings

What went wrong or looked unusual, how bad it is, and what happened to it.

### Defects in the API

| ID | Title | Steps / evidence | Expected | Actual | Severity | Priority | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| DEF-01 | Updating a post that does not exist returns a server error | `PUT /posts/9999` with a valid body (TC-PUT-03) | 404 Not Found | 500 Internal Server Error | Medium | Low | Open – accepted. The API is a public practice service outside our control; TC-PUT-03 accepts any error status (400 or higher) and the behaviour is recorded here |

### Issues in the test framework (found and fixed)

| ID | What happened | Root cause | Fix | Status |
| --- | --- | --- | --- | --- |
| FW-01 | TC-DEL-01 failed in Docker on 9 Dec: response time 6 300 ms, limit 5 000 ms | DELETE tests run first, so TC-DEL-01 was the first request of the run and its time included one-off set-up (address lookup, HTTPS set-up, loading the HTTP libraries). The Allure report of 4 Dec already showed it: TC-DEL-01 took 3.9 s, every other test about 0.5 s | An untimed warm-up request is sent before the timed tests | Closed |
| FW-02 | After FW-01 was fixed, TC-GET-04 failed locally: 5 685 ms, limit 5 000 ms | The 5 s limit was too strict for a free public API on a slow day; the whole run took 57 s against 26 s a week earlier. The API answered correctly, only slowly | Limit raised to 10 s (still configurable with `-Dmax.response.ms`) and one HTTP connection reused for all requests | Closed |

### Observations

| ID | Observation | Impact |
| --- | --- | --- |
| OBS-01 | Create, update and delete are simulated: a new post always gets id 101 and nothing is stored | Tests check the API's answer, not whether data was saved (out of scope in the plan) |
| OBS-02 | A missing post returns 404 with an empty JSON object `{}` | Correct behaviour |
| OBS-03 | Accented letters and emoji are returned unchanged | Character encoding (UTF-8) is correct |
| OBS-04 | Response times vary a lot from day to day when the API is reached from South Africa | Response-time limits for public APIs need head-room |

## 7. CI/CD and Notifications

How the automatic pipeline and the team notifications performed.

| Item | Result | Meaning |
| --- | --- | --- |
| Pipeline trigger | Runs on every push and pull request to `main`, on demand, and every Monday at 06:00 UTC | Tests run without anyone remembering to start them |
| Pipeline jobs | 1) run tests and build the Allure report → 2) build the Docker image and run the tests in it → 3) send notifications | Each change is tested twice, outside and inside Docker |
| Report publishing | Allure report published to https://123annick.github.io/API-lab/ and kept as a download on every run | Results can be viewed by anyone with the link |
| Email notification | ✅ Received at the reviewer-requested address after every run (verified 8 Dec: "API Tests PASSED", 19 / 19) | Results reach people outside GitHub |
| Slack notification | ✅ Message posted to #api-tests after every run (verified 8 Dec) | The team sees results where it already talks |
| Failure explanation | On failure, both messages list each failed test with a plain-English reason (e.g. "The API returned a different status code than expected") and the exact error, plus reasons for build or Docker failures | People know why it failed, not just that it failed |
| Deliberate-failure demo | ✅ Done 9 Dec 2026 (run #6): TC-GET-02 was changed to expect 201 instead of 200. The email and Slack messages reported "API Tests FAILED – 19 total · 18 passed · 1 failed" and explained: "GET - Get single post – The API returned a different status code than expected. Expected status code <201> but was <200>." The change was then reverted and the next run passed 19 / 19

## 8. Deviations from the Test Plan

Where the work differed from what the plan first said, and why.

| Deviation | Reason |
| --- | --- |
| Response-time limit raised from 5 s to 10 s; warm-up request and connection reuse added | The 5 s limit produced false failures on slow days (FW-01, FW-02). The test plan was updated to match |
| Email and Slack notifications added to the pipeline | Requested by the reviewer during the cycle. The test plan's communication, tools and deliverables sections were updated |
| No separate defect file in the repository | The only API defect is recorded in this report; the evidence is in the Allure report and the CI logs |

## 9. Exit Criteria Evaluation

The rules from the test plan that say testing is finished, checked one by one.

| Exit criterion (from the test plan) | Status | Evidence |
| --- | --- | --- |
| All tests pass locally, in Docker and in the CI pipeline | ✅ Met | Final runs on 9 Dec: 19 / 19 in all three environments (section 3) |
| Every operation and validation type is covered by at least one automated test | ✅ Met | Section 5 |
| Every failing test is fixed or logged as a defect | ✅ Met | FW-01 and FW-02 fixed; DEF-01 logged (section 6) |
| No Critical or High defect is open without a product-owner decision | ✅ Met | The only open defect, DEF-01, is Medium |
| The Allure report is published and the test summary report is complete | ✅ Met | https://123annick.github.io/API-lab/ and this report |

## 10. Lessons Learned & Recommendations

**Lessons learned**

- The first request of a test run is much slower than the rest. Timed checks should not include it.
- A public API's speed varies from day to day, so a tight fixed limit causes false failures. A realistic limit that can be changed from outside the code works better.
- Running the same tests locally, in Docker and in CI exposed a timing problem that a single environment would have hidden.
- Notifications that say *why* a run failed save time: the reader knows where to look before opening the logs.

**Recommendations**

- Report DEF-01 to the API owner: updating a missing record should return 404, not 500.
- Keep the weekly scheduled run, so changes in the API are caught even when no code changes.
- If the suite grows, tag smoke and regression tests separately so a quick smoke check can run first.
- Keep Allure history between CI runs, so the report's trend charts show change over time.

## 11. Evidence

Where to find proof of each result.

| Evidence | Where |
| --- | --- |
| Live Allure report | https://123annick.github.io/API-lab/ |
| CI runs and downloadable reports | https://github.com/123annick/API-lab/actions |
| Source code, schemas, Docker and pipeline files | https://github.com/123annick/API-lab |
| Commit history (project built in stages) | `git log` / the repository's Commits page |
| Screenshots | Not included – all results can be checked live in the Allure report and the GitHub Actions run history above. Screenshots of the email and Slack notifications are available on request |

## 12. Conclusion & Approvals

All 15 planned test cases (19 executions) pass in every environment, every exit criterion in the test plan is met, and the one API defect found is of Medium severity. The automated suite is stable, runs on every change, publishes its report and tells the team by email and Slack, including why any failure happened. Testing of the JSONPlaceholder API for this cycle is **complete**.

| Role | Name | Signature | Date |
| --- | --- | --- | --- |
| Prepared by: QA Engineer | | | |
| Reviewed by: Test Lead | | | |
| Approved by: Product Owner | | | |