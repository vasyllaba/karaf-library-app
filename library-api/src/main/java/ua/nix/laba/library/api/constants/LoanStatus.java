package ua.nix.laba.library.api.constants;

public enum LoanStatus {
    ACTIVE("ACTIVE"),
    RETURNED("RETURNED"),
    OVERDUE("OVERDUE");

    private final String value;

    LoanStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static LoanStatus fromValue(String value) {
        for (LoanStatus status : LoanStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid loan status: " + value);
    }

    @Override
    public String toString() {
        return value;
    }
}
