package ua.nix.laba.library.api.events;

import java.time.LocalDateTime;
import java.util.UUID;

public class BookEvent {
    private String eventType;
    private UUID bookId;
    private UUID readerId;
    private UUID loanId;
    private LocalDateTime timestamp;
    private String bookTitle;
    private String readerName;

    public BookEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public BookEvent(String eventType, UUID bookId, UUID readerId, UUID loanId) {
        this();
        this.eventType = eventType;
        this.bookId = bookId;
        this.readerId = readerId;
        this.loanId = loanId;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public UUID getBookId() { return bookId; }
    public void setBookId(UUID bookId) { this.bookId = bookId; }

    public UUID getReaderId() { return readerId; }
    public void setReaderId(UUID readerId) { this.readerId = readerId; }

    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getReaderName() { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }

    @Override
    public String toString() {
        return String.format("BookEvent{eventType='%s', bookId=%s, readerId=%s, loanId=%s, timestamp=%s}",
                eventType, bookId, readerId, loanId, timestamp);
    }
}
