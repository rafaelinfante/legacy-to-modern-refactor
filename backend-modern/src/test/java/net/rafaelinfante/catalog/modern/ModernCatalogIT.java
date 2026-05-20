package net.rafaelinfante.catalog.modern;

import net.rafaelinfante.catalog.contract.AbstractCatalogContract;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Runs the shared contract against the modern Spring Boot app on its embedded server. Same
 * assertions as {@code LegacyCatalogIT} — proving the modernization preserved behaviour.
 */
@SpringBootTest(classes = CatalogApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ModernCatalogIT extends AbstractCatalogContract {

    @LocalServerPort
    private int port;

    @Override
    protected String baseUri() {
        return "http://localhost:" + port;
    }
}
