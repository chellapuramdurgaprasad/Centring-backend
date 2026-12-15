# Master Service

Starter Spring Boot service for the Centring Workforce Platform.

## Technology
- Java 17
- Spring Boot 3.5.7
- Maven
- Spring Web
- Spring Data JPA
- MySQL Connector/J
- Jakarta Validation
- Lombok

## Import into Spring Tool Suite (STS)
1. Extract `master-service.zip` to a folder.
2. Open STS.
3. Select **File -> Import -> Maven -> Existing Maven Projects**.
4. Browse to the extracted `master-service` folder.
5. Ensure `pom.xml` is selected and click **Finish**.
6. Wait for Maven dependencies to download.
7. Set the project JDK/JRE to Java 17 if STS does not select it automatically.

## Import into IntelliJ IDEA
1. Extract the ZIP.
2. Select **File -> Open** and choose the extracted `master-service` folder (or its `pom.xml`).
3. Import it as a Maven project and set the Project SDK to Java 17.

## Before running
1. Confirm MySQL is running and the existing `master_db` schema is present.
2. Open `src/main/resources/application.properties`.
3. Replace `CHANGE_ME` with your local MySQL password.
4. Run `MasterServiceApplication`.

Hibernate is configured with `ddl-auto=validate`, so it will validate mapped entities against the existing schema and will not create or alter tables. At this starter stage, no entities have been added yet, so the next step is to configure and verify the database connection before implementing registration.

Do not commit real database passwords to source control.
