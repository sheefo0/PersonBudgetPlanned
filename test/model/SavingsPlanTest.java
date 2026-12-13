package model;

import exception.InvalidAmountException;
import exception.InvalidPlanDateException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SavingsPlanTest {

    private final LocalDate start = LocalDate.of(2026, 1, 1);

    @Test
    void endDateMustBeAfterStartDate() {
        assertThrows(InvalidPlanDateException.class,
                () -> new SavingsPlan(1, "Phone", 1000, start, start.minusDays(1)));
    }

    @Test
    void targetMustBePositive() {
        assertThrows(InvalidAmountException.class,
                () -> new SavingsPlan(1, "Phone", 0, start, start.plusDays(10)));
    }

    @Test
    void planIsCompleteWhenTargetIsReached() throws Exception {
        SavingsPlan plan = new SavingsPlan(1, "Headphones", 1000, start, start.plusDays(30));
        plan.allocateFunds(900);
        assertFalse(plan.isComplete());
        plan.allocateFunds(100);
        assertTrue(plan.isComplete());
        assertEquals(0.0, plan.getRemainingAmount(), 0.001);
    }

    @Test
    void daysRemainingCountsToTheEndDate() throws Exception {
        SavingsPlan plan = new SavingsPlan(1, "Gift", 500, start, start.plusDays(10));
        assertEquals(7L, plan.getDaysRemaining(start.plusDays(3)).longValue());
    }
}
