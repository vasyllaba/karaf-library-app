package ua.nix.laba.library.persistence.config;

import com.datastax.driver.core.Cluster;
import com.datastax.driver.core.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.exception.PersistenceException;

public class CassandraConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(CassandraConfig.class);

    private Cluster cluster;
    private Session session;

    private String contactPoints = "localhost";
    private int port = 9042;
    private String keyspace = "library_ks";

    public void init() {
        try {
            LOGGER.info("Initializing Cassandra connection to {}:{}", contactPoints, port);

            cluster = Cluster.builder()
                    .addContactPoint(contactPoints)
                    .withPort(port)
                    .build();

            session = cluster.connect(keyspace);
            LOGGER.info("Successfully connected to Cassandra keyspace: {}", keyspace);

        } catch (Exception e) {
            throw new PersistenceException("Failed to connect to Cassandra", e);
        }
    }

    public void destroy() {
        try {
            if (session != null) {
                session.close();
                LOGGER.info("Cassandra session closed");
            }
            if (cluster != null) {
                cluster.close();
                LOGGER.info("Cassandra cluster connection closed");
            }
        } catch (Exception e) {
            LOGGER.warn("Error during Cassandra cleanup", e);
        }
    }

    public Session getSession() {
        if (session == null || session.isClosed()) {
            throw new IllegalStateException("Cassandra session is not initialized or closed");
        }
        return session;
    }

    public String getContactPoints() {
        return contactPoints;
    }

    public void setContactPoints(String contactPoints) {
        this.contactPoints = contactPoints;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getKeyspace() {
        return keyspace;
    }

    public void setKeyspace(String keyspace) {
        this.keyspace = keyspace;
    }
}
