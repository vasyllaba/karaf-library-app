package ua.nix.laba.library.api.jms;

import ua.nix.laba.library.api.events.BookEvent;

public interface ILibraryEventPublisher {
    void publishLoanEvent(BookEvent event);
    void publishReturnEvent(BookEvent event);
    void publishLoanOverdueEvent(BookEvent event);
}
