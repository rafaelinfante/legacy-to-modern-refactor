package net.rafaelinfante.catalog.legacy;

import net.rafaelinfante.catalog.contract.AbstractCatalogContract;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.webapp.WebAppContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * The same contract against the legacy app on a real MySQL 8, so it is proven on the production
 * engine exactly like the modern module (see {@code CatalogMySqlIT}).
 *
 * <p>The Testcontainers JDBC URL ({@code jdbc:tc:mysql:...}) starts the container on first connect,
 * which suits a non-Spring-Boot app. The datasource settings are pushed in as system properties;
 * the XML {@code <context:property-placeholder>} consults the environment before the bundled
 * {@code application.properties}, so these override the H2 defaults used by {@code mvn jetty:run}.
 */
class LegacyMySqlIT extends AbstractCatalogContract {

    private static Server server;
    private static int port;

    @BeforeAll
    static void startServer() throws Exception {
        System.setProperty("jdbc.driverClassName", "org.testcontainers.jdbc.ContainerDatabaseDriver");
        System.setProperty("jdbc.url", "jdbc:tc:mysql:8.0:///catalog");
        System.setProperty("jdbc.username", "test");
        System.setProperty("jdbc.password", "test");
        System.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");

        server = new Server(0);
        WebAppContext context = new WebAppContext();
        context.setContextPath("/");
        context.setResourceBase("src/main/webapp");
        context.setParentLoaderPriority(true);
        server.setHandler(context);
        server.start();
        port = ((ServerConnector) server.getConnectors()[0]).getLocalPort();
    }

    @AfterAll
    static void stopServer() throws Exception {
        if (server != null) {
            server.stop();
        }
        System.clearProperty("jdbc.driverClassName");
        System.clearProperty("jdbc.url");
        System.clearProperty("jdbc.username");
        System.clearProperty("jdbc.password");
        System.clearProperty("hibernate.dialect");
    }

    @Override
    protected String baseUri() {
        return "http://localhost:" + port;
    }
}
