package ua.nix.laba.library.jms.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.events.BookEvent;
import ua.nix.laba.library.api.jms.ILibraryEventPublisher;
import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.TextMessage;

public class LibraryEventPublisher implements ILibraryEventPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(LibraryEventPublisher.class);

    private ConnectionFactory connectionFactory;
    private Queue loanEventsQueue;
    private Queue returnEventsQueue;
    private Queue overdueEventsQueue;
    private ObjectMapper objectMapper;

    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        LOGGER.info("BookEventPublisher initialized");
    }

    public void publishLoanEvent(BookEvent event) {
        publishEvent(event, loanEventsQueue, "loan");
    }

    public void publishReturnEvent(BookEvent event) {
        publishEvent(event, returnEventsQueue, "return");
    }

    @Override
    public void publishLoanOverdueEvent(BookEvent event) {
        publishEvent(event, overdueEventsQueue, "loan");
    }

    private void publishEvent(BookEvent event, Queue queue, String eventType) {
        if (connectionFactory == null || queue == null) {
            LOGGER.warn("JMS not configured, skipping {} event publication", eventType);
            return;
        }

        Connection connection = null;
        Session session = null;
        MessageProducer producer = null;

        try {
            connection = connectionFactory.createConnection();
            session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            producer = session.createProducer(queue);

            String eventJson = objectMapper.writeValueAsString(event);
            TextMessage message = session.createTextMessage(eventJson);

            message.setStringProperty("eventType", event.getEventType());
            message.setStringProperty("bookId", event.getBookId().toString());
            message.setStringProperty("readerId", event.getReaderId().toString());

            producer.send(message);
            LOGGER.debug("Published {} event: {}", eventType, event);

        } catch (Exception e) {
            LOGGER.error("Failed to publish {} event: {}", eventType, event, e);
        } finally {
            closeResources(producer, session, connection);
        }
    }

    private void closeResources(MessageProducer producer, Session session, Connection connection) {
        try {
            if (producer != null) producer.close();
            if (session != null) session.close();
            if (connection != null) connection.close();
        } catch (JMSException e) {
            LOGGER.warn("Error closing JMS resources", e);
        }
    }

    public void setConnectionFactory(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void setLoanEventsQueue(Queue loanEventsQueue) {
        this.loanEventsQueue = loanEventsQueue;
    }

    public void setReturnEventsQueue(Queue returnEventsQueue) {
        this.returnEventsQueue = returnEventsQueue;
    }

    public void setOverdueEventsQueue(Queue overdueEventsQueue) {
        this.overdueEventsQueue = overdueEventsQueue;
    }
}
