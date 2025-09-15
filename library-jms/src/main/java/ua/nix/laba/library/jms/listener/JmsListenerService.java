package ua.nix.laba.library.jms.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.Queue;
import javax.jms.Session;

public class JmsListenerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(JmsListenerService.class);

    private ConnectionFactory connectionFactory;
    private Queue loanEventsQueue;
    private Queue returnEventsQueue;
    private Queue overdueEventsQueue;
    private BookEventListener bookEventListener;

    private Connection connection;
    private Session session;
    private MessageConsumer loanConsumer;
    private MessageConsumer returnConsumer;
    private MessageConsumer overdueConsumer;

    public void init() {
        if (connectionFactory == null) {
            LOGGER.warn("JMS ConnectionFactory not configured, listeners will not be started");
            return;
        }

        try {
            connection = connectionFactory.createConnection();
            session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);

            if (loanEventsQueue != null) {
                loanConsumer = session.createConsumer(loanEventsQueue);
                loanConsumer.setMessageListener(bookEventListener);
                LOGGER.info("Loan events listener started");
            }

            if (returnEventsQueue != null) {
                returnConsumer = session.createConsumer(returnEventsQueue);
                returnConsumer.setMessageListener(bookEventListener);
                LOGGER.info("Return events listener started");
            }

            if (overdueEventsQueue != null) {
                overdueConsumer = session.createConsumer(overdueEventsQueue);
                overdueConsumer.setMessageListener(bookEventListener);
                LOGGER.info("Overdue events listener started");
            }

            connection.start();
            LOGGER.info("JMS listeners initialized and started");

        } catch (JMSException e) {
            LOGGER.error("Failed to initialize JMS listeners", e);
            cleanup();
        }
    }

    public void destroy() {
        cleanup();
        LOGGER.info("JMS listeners destroyed");
    }

    private void cleanup() {
        try {
            if (loanConsumer != null) {
                loanConsumer.close();
            }
            if (returnConsumer != null) {
                returnConsumer.close();
            }
            if (overdueConsumer != null) {
                overdueConsumer.close();
            }
            if (session != null) {
                session.close();
            }
            if (connection != null) {
                connection.close();
            }
        } catch (JMSException e) {
            LOGGER.warn("Error during JMS cleanup", e);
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

    public void setBookEventListener(BookEventListener bookEventListener) {
        this.bookEventListener = bookEventListener;
    }
}
