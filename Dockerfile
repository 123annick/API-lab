# ---------------------------------------------------------------
# A ready-made "box" containing Java 17 + Maven, so the tests run
# the same way on any computer, laptop or server.
# ---------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-17

WORKDIR /app

# 1) Copy only the dependency list first and download libraries.
#    Docker caches this step, so later builds are much faster.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline dependency:resolve-plugins \
 && mvn -B -q dependency:get -Dartifact=org.aspectj:aspectjweaver:1.9.22.1

# 2) Copy the test code.
COPY src ./src

# 3) When the container starts: run the tests, then build the Allure report
#    (the report is built even if a test fails, so you can see why).
#    Results land in /app/target - mount a folder there to keep them.
CMD ["sh", "-c", "mvn -B test; status=$?; mvn -B -q allure:report; exit $status"]
