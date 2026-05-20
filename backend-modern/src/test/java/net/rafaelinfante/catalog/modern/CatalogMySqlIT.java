package net.rafaelinfante.catalog.modern;

import net.rafaelinfante.catalog.contract.AbstractCatalogContract;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * The same contract again, this time against the modern app running on a real MySQL 8 in a
 * container — so the Flyway migrations and Hibernate mappings are exercised on the production
 * engine, not just H2.
 */
@Testcontainers
@SpringBootTest(classes = CatalogApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogMySqlIT extends AbstractCatalogContract {

    @Container
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    @LocalServerPort
    private int port;

    @Override
    protected String baseUri() {
        return "http://localhost:" + port;
    }
}
