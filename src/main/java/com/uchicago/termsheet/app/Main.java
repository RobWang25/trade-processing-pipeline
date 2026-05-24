package com.uchicago.termsheet.app;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.apache.camel.CamelContext;
import org.apache.camel.component.jms.JmsComponent;
import org.apache.camel.impl.DefaultCamelContext;
import org.messaginghub.pooled.jms.JmsPoolConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point. Connects to a standalone ActiveMQ Artemis broker over TCP,
 * wires it into Camel as the {@code jms} component, registers the route
 * builder, and runs until interrupted.
 *
 * <p>Expects the broker to be running at {@code tcp://localhost:61616}
 * with credentials {@code admin/admin}. To start a broker:
 * <pre>
 *   bin\artemis create C:\artemis-broker --user admin --password admin --require-login
 *   cd C:\artemis-broker
 *   bin\artemis run
 * </pre>
 *
 * <p>Once running, the Artemis web console is available at
 * <a href="http://localhost:8161/console">http://localhost:8161/console</a>.
 */
public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private static final String BROKER_URL = System.getProperty("brokerUrl", "tcp://localhost:61616");
    private static final String BROKER_USER = System.getProperty("brokerUser", "admin");
    private static final String BROKER_PASSWORD = System.getProperty("brokerPassword", "admin");

    public static void main(String[] args) throws Exception {
        log.info("connecting to broker at {}", BROKER_URL);

        // 1. JMS connection factory pointing at the standalone broker.
        ActiveMQConnectionFactory amq = new ActiveMQConnectionFactory(
                BROKER_URL, BROKER_USER, BROKER_PASSWORD);

        // 2. Wrap it in a connection pool to avoid opening a new TCP connection
        //    for every send/receive. Camel reuses pooled connections across routes.
        JmsPoolConnectionFactory pool = new JmsPoolConnectionFactory();
        pool.setConnectionFactory(amq);
        pool.setMaxConnections(8);

        // 3. Camel context with the JMS component bound to the pool.
        CamelContext camel = new DefaultCamelContext();
        camel.addComponent("jms", JmsComponent.jmsComponent(pool));
        camel.addRoutes(new PipelineRoutes());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                camel.stop();
                pool.stop();
            } catch (Exception ignored) { }
        }));

        camel.start();
        log.info("pipeline running — drop files into sample-input/{xml,json,csv}");
        log.info("Artemis console available at http://localhost:8161/console");

        // Keep the JVM alive.
        Thread.currentThread().join();
    }
}

