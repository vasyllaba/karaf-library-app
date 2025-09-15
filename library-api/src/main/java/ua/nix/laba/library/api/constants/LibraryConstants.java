package ua.nix.laba.library.api.constants;

public final class LibraryConstants {

    public static final String EVENT_BOOK_LOANED = "BOOK_LOANED";
    public static final String EVENT_BOOK_RETURNED = "BOOK_RETURNED";
    public static final String EVENT_LOAN_OVERDUE =  "LOAN_OVERDUE";

    public static final int DEFAULT_LOAN_PERIOD_DAYS = 0;

    private LibraryConstants() {
    }
}
