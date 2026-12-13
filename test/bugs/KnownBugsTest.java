package bugs;

import exception.InsufficientFundsException;
import model.SavingsPlan;
import model.Withdrawal;
import org.junit.jupiter.api.Test;
import strategy.StrictBufferStrategy;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

// These tests describe what SHOULD happen. They FAIL on the current code,
// which proves the bugs from Section 9.4 of the report. After a fix they turn green.
class KnownBugsTest {

    private final LocalDate today = LocalDate.of(2026, 12, 13);

    @Test
    void B1_exceptionKeepsItsMessage() throws Exception {
        Withdrawal w = new Withdrawal(1, 500, today, "Food", "");
        InsufficientFundsException e = assertThrows(InsufficientFundsException.class, () -> w.applyTo(100));
        assertNotNull(e.getMessage());   // fails: constructors never call super(message)
    }

    @Test
    void B3_strictOnLastDayAsksForTheRemainingMoney() throws Exception {
        SavingsPlan plan = new SavingsPlan(1, "Ticket", 1000, today.minusDays(10), today);
        plan.allocateFunds(100);
        assertEquals(900.0, new StrictBufferStrategy().calculateRequiredDailySaving(plan, today), 0.001);
        // fails: returns 0.0 (the number of days left, not money)
    }

    @Test
    void B4_progressIsAPercentage() throws Exception {
        SavingsPlan plan = new SavingsPlan(1, "Bike", 1000, today, today.plusDays(30));
        plan.allocateFunds(500);
        assertEquals(50.0, plan.getProgressPercentage(), 0.001);   // fails: returns 0.5
    }
}
