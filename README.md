# Planner 5D sofa tests

UI and API tests for adding a sofa in the Planner 5D editor.
Java 17, Maven, TestNG, Selenium, Rest Assured, Allure.

api-framework has the API client and API tests, ui-tests has the Selenium tests and uses api-framework for sign in, project setup and API checks.

## Run

You need JDK 17 and Chrome. Set the test account password first:

```
./mvnw clean install -Duser.password=<password>
```

Other options:

```
./mvnw test -pl api-framework -Duser.password=<password>
./mvnw test -Dgroups=smoke -Duser.password=<password>
./mvnw test -pl ui-tests -Dheadless=true -Duser.password=<password>
```

The password can also be set with the P5D_USER_PASSWORD environment variable. On Windows use mvnw.cmd.

Allure results are in target/allure-results of each module. Screenshots of failed UI tests are in ui-tests/target/failures.

## Notes

Tests sign in through the API and put the session cookies into the browser, because the web sign up only sends one time email codes.
Every UI test creates its own empty room project through the API and deletes it at the end, so tests can run in parallel.
The sofa id is taken from the catalog image path and then checked in the project JSON returned by the API.
The editor sometimes loads slowly from the CDN, so it reloads once if it does not start and a failed UI test is retried once.
