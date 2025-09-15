package ua.nix.laba.library.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.service.LoanService;

import java.time.LocalDate;

public class OverdueLoanCheckTask implements Runnable {
    public static final Logger LOGGER = LoggerFactory.getLogger(OverdueLoanCheckTask.class);

    private LoanService loanService;

    @Override
    public void run() {
        try {
            LOGGER.info("Starting scheduled task to check for overdue loans...");

            LocalDate dateToCheck = LocalDate.now();

            int updatedCount = loanService.updateOverdueLoans(dateToCheck);

            LOGGER.info("Scheduled task finished. Updated {} overdue loans.", updatedCount);
        } catch (Exception e) {
            LOGGER.error("An error occurred during the scheduled overdue loan check.", e);
        }
    }

    public void setLoanService(LoanService loanService) {
        this.loanService = loanService;
    }
}
