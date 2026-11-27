# Project Work Summary: Movies Case Study

This document provides a detailed description of the work, debugging, and configuration changes performed on the "movies-case-study" project.

## 1. Initial Goal: Enable HBase Integration

The primary objective was to switch the application's data source from the in-memory H2 database to an external HBase instance.

- **Action:** The `hbase.enabled` property in `application.properties` was set to `true`.
- **Problem:** This immediately caused the application to fail on startup with a `java.lang.NoSuchMethodError`.

## 2. Phase 1: Resolving Hadoop/HBase Dependency Conflicts

The initial startup failure was traced to version mismatches and classpath conflicts between Spring Boot's dependencies and those required by Hadoop and HBase.

### Key Issues & Resolutions:

1.  **`NoSuchMethodError`:**
    *   **Diagnosis:** Caused by incompatible versions of Hadoop-related libraries being pulled onto the classpath.
    *   **Solution:** The `pom.xml` was refactored. `hadoop-mapreduce-client-core` and `hbase-mapreduce` dependencies were added with a `provided` scope to resolve compilation errors in `YearGenreCountJob.java` that appeared after cleaning the POM.

2.  **`ClassCastException`: `jakarta.servlet` vs. `javax.servlet`:**
    *   **Diagnosis:** After fixing the initial error, a more persistent `ClassCastException` occurred. This was identified as the core conflict: Spring Boot 3 uses the modern `jakarta.servlet.*` API, but the Hadoop/HBase dependencies transitively included the legacy `javax.servlet.*` API, causing a class loading collision.
    *   **Solution Attempts:**
        *   A systematic approach was taken to isolate and exclude the legacy servlet APIs from the `hadoop-common` dependency in `pom.xml`.
        *   Multiple exclusions were added, including `org.eclipse.jetty:*`, `javax.servlet:*`, `javax.servlet.jsp:*`, and `com.sun.jersey:jersey-servlet`.
        *   **Outcome:** This strategy was ultimately unsuccessful. The conflict is deeply embedded in the Hadoop 3.3.x client, and simple exclusions were not sufficient to resolve it. The HBase integration remains **blocked** by this issue.

## 3. Phase 2: Configuring the MapReduce Job JAR

While the HBase integration was blocked, work was done to correctly package the standalone MapReduce job.

- **Action:** The `maven-shade-plugin` configuration in `pom.xml` was significantly enhanced.
- **Key Changes:**
    1.  **Set Main Class:** A manifest transformer was added to set `com.example.movies.jobs.YearGenreCountJob` as the main entry point for the shaded "mr" (MapReduce) JAR.
    2.  **Exclude Spring Boot Loader:** Filters were added to remove Spring Boot's loader and `BOOT-INF` directory, which are not needed for a standard Hadoop job JAR.
    3.  **Optimize Dependencies:** An `<artifactSet>` was configured to exclude all Spring Boot, Spring Framework, Hibernate, and H2 dependencies from the final MapReduce JAR, making it leaner and preventing potential classpath issues when running on a Hadoop cluster.

## 4. Phase 3: Debugging Security and Frontend Authentication

With the HBase mode temporarily disabled (`hbase.enabled=false`), the focus shifted to fixing issues with the web application's security and login functionality.

- **Problem:** Users were unable to log in, receiving `401 Unauthorized` errors. Static content like `login.html` was also inaccessible.
- **Debugging Plan (In Progress):**
    1.  **Start Application:** Successfully started the Spring Boot application.
    2.  **Smoke Test Login:** Confirmed that POST requests to `/api/auth/login` were failing.
    3.  **Analyze Security Configuration:** The current effort is focused on `JwtAuthenticationFilter` and `SecurityConfig` to ensure:
        *   Public endpoints (`/api/auth/**`, `/login.html`, `/`, etc.) are correctly bypassed by the security filter.
        *   The frontend (`index.html`) correctly retrieves the JWT from `localStorage` and includes it in the `Authorization` header for subsequent requests.
        *   Any misconfigurations related to secure cookies or filter ordering are identified and fixed.

## Current Project Status

- **HBase Integration:** **Blocked**. The application **cannot** run with `hbase.enabled=true` due to the unresolved `jakarta.servlet` vs. `javax.servlet` dependency conflict.
- **MapReduce Job:** **Configured**. The `pom.xml` is now correctly set up to build a standalone, executable JAR for the MapReduce job.
- **Web Application:** **Active Debugging**. The application is running with the H2 database. The current priority is resolving the `401 Unauthorized` errors to restore login functionality.
