package net.rafaelinfante.catalog.legacy;

import net.rafaelinfante.catalog.contract.AbstractCatalogContract;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.webapp.WebAppContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * Runs the shared contract against the real legacy WAR, booted in an embedded Jetty 9.4 — the
 * last Servlet-4 / javax line, so it loads web.xml, the Spring XML contexts and HibernateTemplate
 * exactly as a Tomcat deployment would.
 */
class LegacyCatalogIT extends AbstractCatalogContract {

    private static Server server;
    private static int port;

    @BeforeAll
    static void startServer() throws Exception {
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
    }

    @Override
    protected String baseUri() {
        return "http://localhost:" + port;
    }
}
