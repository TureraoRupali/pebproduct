package com.harborline.carelink.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class PostgresFhirEventBridge {

    static final String CHANNEL = "harborline_fhir";

    private static final Logger log = LoggerFactory.getLogger(PostgresFhirEventBridge.class);

    private final DataSource dataSource;
    private final ObjectMapper objectMapper;
    private final RealtimeHub hub;
    private final AtomicBoolean listening = new AtomicBoolean(false);
    private volatile boolean running;
    private Thread listenerThread;
    private Connection listenConnection;

    public PostgresFhirEventBridge(DataSource dataSource, ObjectMapper objectMapper, RealtimeHub hub) {
        this.dataSource = dataSource;
        this.objectMapper = objectMapper;
        this.hub = hub;
    }

    @EventListener
    public void onChange(FhirChangeEvent event) {
        if (listening.get() && notifyCluster(event)) {
            return;
        }
        hub.broadcast(event);
    }

    @jakarta.annotation.PostConstruct
    public void start() {
        running = true;
        listenerThread = new Thread(this::listen, "harborline-fhir-events");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    @jakarta.annotation.PreDestroy
    public void stop() {
        running = false;
        listening.set(false);
        closeListenConnection();
        if (listenerThread != null) {
            listenerThread.interrupt();
        }
    }

    private boolean notifyCluster(FhirChangeEvent event) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT pg_notify(?, ?)")) {
            statement.setString(1, CHANNEL);
            statement.setString(2, objectMapper.writeValueAsString(event));
            statement.execute();
            return true;
        } catch (Exception ex) {
            log.warn("FHIR event notify failed; broadcasting on this node only");
            return false;
        }
    }

    private void listen() {
        while (running) {
            try {
                listenConnection = dataSource.getConnection();
                try (Statement statement = listenConnection.createStatement()) {
                    statement.execute("LISTEN " + CHANNEL);
                }
                listening.set(true);
                PGConnection pgConnection = listenConnection.unwrap(PGConnection.class);
                while (running) {
                    PGNotification[] notifications = pgConnection.getNotifications(5000);
                    if (notifications == null) {
                        continue;
                    }
                    for (PGNotification notification : notifications) {
                        hub.broadcast(objectMapper.readValue(notification.getParameter(), FhirChangeEvent.class));
                    }
                }
            } catch (Exception ex) {
                listening.set(false);
                closeListenConnection();
                if (running) {
                    log.warn("FHIR event listener disconnected; retrying");
                    sleepQuietly();
                }
            }
        }
    }

    private void closeListenConnection() {
        if (listenConnection != null) {
            try {
                listenConnection.close();
            } catch (Exception ignored) {
                // Connection is already unusable.
            }
            listenConnection = null;
        }
    }

    private static void sleepQuietly() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
