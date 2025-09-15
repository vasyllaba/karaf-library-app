package ua.nix.laba.library.jms.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.constants.LibraryConstants;
import ua.nix.laba.library.api.events.BookEvent;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;

public class BookEventListener implements MessageListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookEventListener.class);
    private static final Logger AUDIT_LOGGER = LoggerFactory.getLogger("library.audit");

    private ObjectMapper objectMapper;

    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        LOGGER.info("BookEventListener initialized");
    }

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                TextMessage textMessage = (TextMessage) message;
                String eventJson = textMessage.getText();

                BookEvent event = objectMapper.readValue(eventJson, BookEvent.class);
                processEvent(event);

                message.acknowledge();

            } else {
                LOGGER.warn("Received non-text message: {}", message.getClass().getSimpleName());
            }
        } catch (Exception e) {
            LOGGER.error("Error processing book event message", e);
        }
    }

    private void processEvent(BookEvent event) {
        try {
            if (LibraryConstants.EVENT_LOAN_OVERDUE.equals(event.getEventType())) {
                AUDIT_LOGGER.warn("OVERDUE_ALERT: {} | Book: {} | Reader: {} | Loan: {} | Time: {}",
                        event.getEventType(),
                        event.getBookId(),
                        event.getReaderId(),
                        event.getLoanId(),
                        event.getTimestamp());
            } else {
                AUDIT_LOGGER.info("BOOK_EVENT: {} | Book: {} | Reader: {} | Loan: {} | Time: {}",
                        event.getEventType(),
                        event.getBookId(),
                        event.getReaderId(),
                        event.getLoanId(),
                        event.getTimestamp());
            }

            LOGGER.debug("Processed book event: {}", event);

        } catch (Exception e) {
            LOGGER.error("Error processing book event: {}", event, e);
        }
    }
}
