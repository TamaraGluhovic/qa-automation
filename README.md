# DemoQA QA Automation Framework (FE & BE)

A Maven-based Java test automation framework covering both **Frontend (UI)** and **Backend (API)** testing against [DemoQA](https://demoqa.com/), built with clearly separated layers, reusable abstractions, and independent execution profiles.

---

## Architecture Overview

```text
qa-automation/
├── .github/workflows/qa-tests.yml      # CI pipeline (separate BE and FE jobs)
├── pom.xml                             # Maven config with -Pfe / -Pbe profiles
└── src/
    ├── main/
    │   ├── java/com/qa/demoqa/
    │   │   ├── config/
    │   │   │   └── ConfigManager.java          # Centralized config + -D overrides
    │   │   ├── utils/
    │   │   │   ├── FileUtils.java              # Temp files, cleanup, JPEG header check
    │   │   │   └── TestDataFactory.java        # Unique usernames, emails, passwords
    │   │   ├── fe/
    │   │   │   ├── driver/DriverManager.java   # ThreadLocal WebDriver (Chrome/Edge/Firefox)
    │   │   │   ├── core/BasePage.java          # Explicit-wait Selenium wrappers
    │   │   │   └── pages/
    │   │   │       ├── WebTablesPage.java      # Page Object for /webtables
    │   │   │       └── UploadDownloadPage.java # Page Object for /upload-download
    │   │   └── be/
    │   │       ├── endpoints/Endpoints.java    # Centralized API paths
    │   │       ├── spec/ApiSpecFactory.java    # Reusable Request/Response specs
    │   │       ├── models/                     # Jackson POJOs for request/response bodies
    │   │       └── clients/
    │   │           ├── AccountClient.java      # Account v1 API client
    │   │           └── BookStoreClient.java    # BookStore v1 API client
    │   └── resources/
    │       ├── config.properties               # Environment & browser defaults
    │       └── logback.xml                     # Console + file logging
    └── test/
        ├── java/com/qa/demoqa/
        │   ├── listeners/TestListener.java     # Execution logging + FE failure screenshots
        │   ├── fe/
        │   │   ├── base/BaseFeTest.java        # Driver lifecycle per test method
        │   │   └── tests/
        │   │       ├── WebTablesTest.java      # Positive & negative Web Tables tests
        │   │       └── UploadDownloadTest.java # Upload & download validation tests
        │   └── be/
        │       ├── base/BaseBeTest.java        # Shared API clients & user cleanup helper
        │       └── tests/
        │           ├── BookStoreFlowTest.java         # Full E2E CRUD API flow
        │           ├── AccountNegativeApiTest.java    # Account negative scenarios
        │           └── BookStoreNegativeApiTest.java  # BookStore negative scenarios
        └── resources/
            ├── testng-fe.xml
            ├── testng-be.xml
            └── testng-all.xml
```

### Key Design Decisions
- **Clear FE / BE separation:** Frontend (`com.qa.demoqa.fe.*`) and Backend (`com.qa.demoqa.be.*`) live in distinct packages, have dedicated TestNG suite XMLs (`testng-fe.xml`, `testng-be.xml`), and run independently via Maven profiles (`-Pfe`, `-Pbe`).
- **Page Object Model & Wrapper Methods:** `BasePage` centralizes explicit `WebDriverWait` logic (`click`, `type`, `uploadFile`, `getText`, `isDisplayed`, `isFieldValid`, `scrollIntoView`, and JS click fallback for DemoQA overlays). Zero `Thread.sleep` calls are used anywhere.
- **Thread-Safe Driver Management:** `DriverManager` uses `ThreadLocal<WebDriver>`, configures custom download directories, and guarantees teardown in `@AfterMethod`.
- **Reusable API Specs & Typed Models:** `ApiSpecFactory` defines reusable `RequestSpecification` and `ResponseSpecification` objects; `AccountClient` and `BookStoreClient` encapsulate HTTP communication (`GET`, `POST`, `PUT`, `DELETE`) using Jackson POJOs.
- **Automatic Cleanup & Data Isolation:** Every test generates unique data via `TestDataFactory`. Created Web Tables rows, temp upload/download files, and API users are automatically cleaned up after execution.
- **Observability:** SLF4J + Logback writes structured logs to console and `target/logs/test-execution.log`. `TestListener` automatically saves PNG screenshots on FE test failures to `target/screenshots/`.

---

## Covered Test Scenarios

### Frontend (UI) — 6 Tests (3 Positive, 3 Negative)
| Page | Test Method | Type | What Is Verified |
|------|-------------|------|------------------|
| Web Tables | `shouldAddValidRecord` | Positive | Adds valid employee, searches by email, asserts all 6 columns, edits record, deletes row & verifies empty state |
| Web Tables | `shouldRejectEmptyRequiredFields` | Negative | Submits blank form, asserts modal stays open, `was-validated` class applied, all 6 fields invalid |
| Web Tables | `shouldRejectInvalidEmailAndNumericFields` | Negative | Submits invalid email + non-numeric age/salary, asserts HTML5 validity fails & row count unchanged |
| Web Tables | `shouldShowNoRowsWhenSearchingNonExistentRecord` | Negative | Searches random string, asserts 0 rows and `No rows found` message |
| Upload & Download | `shouldUploadValidFileSuccessfully` | Positive | Uploads generated `.txt` file and verifies displayed `#uploadedFilePath` ends with exact filename |
| Upload & Download | `shouldDownloadFileSuccessfully` | Positive | Clicks download, explicitly waits for `sampleFile.jpeg`, verifies non-empty size & valid JPEG magic bytes (`FF D8 FF`) |

### Backend (API) — 14 Tests (8-Step E2E Positive Flow + 6 Negative)
| Class | Test Method | Type | HTTP | Expected Result |
|-------|-------------|------|------|-----------------|
| `BookStoreFlowTest` | `shouldCreateNewUser` | Positive | `POST /Account/v1/User` | `201`, valid `userID`, empty books |
| `BookStoreFlowTest` | `shouldAuthenticateUser` | Positive | `POST /Account/v1/GenerateToken`, `POST /Account/v1/Authorized` | `200`, `Success` token & `true` |
| `BookStoreFlowTest` | `shouldFetchAvailableBooks` | Positive | `GET /BookStore/v1/Books` | `200`, >= 2 books with ISBN/title |
| `BookStoreFlowTest` | `shouldAddBookToUserCollection` | Positive | `POST /BookStore/v1/Books` | `201`, book ISBN returned |
| `BookStoreFlowTest` | `shouldVerifyBookWasAdded` | Positive | `GET /Account/v1/User/{userId}` | `200`, user owns added ISBN |
| `BookStoreFlowTest` | `shouldReplaceBookInUserCollection` | Positive | `PUT /BookStore/v1/Books/{isbn}` | `200`, collection updated to new ISBN |
| `BookStoreFlowTest` | `shouldRemoveBookFromUserCollection` | Positive | `DELETE /BookStore/v1/Book` | `204` |
| `BookStoreFlowTest` | `shouldVerifyBookWasRemoved` | Positive | `GET /Account/v1/User/{userId}` | `200`, user's books list is empty |
| `AccountNegativeApiTest` | `shouldRejectCreateUserWithWeakPassword` | Negative | `POST /Account/v1/User` | `400`, code `1300` |
| `AccountNegativeApiTest` | `shouldRejectCreateUserWithoutPassword` | Negative | `POST /Account/v1/User` | `400`, code `1200` |
| `AccountNegativeApiTest` | `shouldRejectDuplicateUserCreation` | Negative | `POST /Account/v1/User` | `406`, code `1204` |
| `AccountNegativeApiTest` | `shouldRejectGetUserWithoutAuthorization` | Negative | `GET /Account/v1/User/{userId}` | `401`, code `1200` |
| `BookStoreNegativeApiTest` | `shouldRejectAddBookWithInvalidIsbn` | Negative | `POST /BookStore/v1/Books` | `400`, code `1205` |
| `BookStoreNegativeApiTest` | `shouldRejectGetBookWithNonExistentIsbn` | Negative | `GET /BookStore/v1/Book?ISBN=...` | `400`, code `1205` |

---

## Prerequisites
- **Java JDK 8+** (project compiles against Java 8 for broad compatibility; tested with JDK 8 and compatible with JDK 11/17/21)
- **Apache Maven 3.6+**
- **Browser** (for FE tests): Google Chrome, Microsoft Edge, or Mozilla Firefox (drivers are automatically resolved by WebDriverManager)
- Internet access to `https://demoqa.com`

---

## How to Run

### Run Both FE and BE Suites
```bash
mvn test
```

### Run Backend (API) Tests Only
```bash
mvn test -Pbe
```

### Run Frontend (UI) Tests Only
```bash
# Default (Chrome, headed)
mvn test -Pfe

# Headless Chrome
mvn test -Pfe -Dbrowser=chrome -Dheadless=true

# Microsoft Edge (headless)
mvn test -Pfe -Dbrowser=edge -Dheadless=true

# Mozilla Firefox (headless)
mvn test -Pfe -Dbrowser=firefox -Dheadless=true
```

### Reports & Artifacts
After execution:
- **TestNG HTML/XML reports:** `target/surefire-reports/`
- **Execution log:** `target/logs/test-execution.log`
- **Failure screenshots (FE):** `target/screenshots/`

---

## Known Limitations & Possible Next Steps
- **Public DemoQA stability:** `demoqa.com` is a shared public environment that occasionally displays third-party ad overlays (handled in `BasePage.removeAdBanners()`) or experiences transient latency.
- **No Allure / ExtentReports integration yet:** Currently relies on TestNG Surefire reports, Logback logs, and failure screenshots to keep dependencies minimal. Allure TestNG can be added cleanly via listener integration.
- **Sequential API flow:** `BookStoreFlowTest` uses `dependsOnMethods` because each step operates on the user/book state created by the previous step; negative tests remain independent and isolated.
- **Future improvements:** Data-driven parameterization via TestNG `@DataProvider` for additional Web Tables edge cases, JSON Schema validation for BE responses, and Docker/Selenium Grid support.
