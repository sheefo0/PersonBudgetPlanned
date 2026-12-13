package strategy;

import model.SavingsPlan;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ForecastStrategyTest {

    private final LocalDate start = LocalDate.of(2026, 1, 1);

    // a 10-day plan for 1000, with 100 saved; "today" is day 1, so 9 days are left
    private SavingsPlan plan() throws Exception {
        SavingsPlan plan = new SavingsPlan(1, "Laptop", 1000, start, start.plusDays(10));
        plan.allocateFunds(100);
        return plan;
    }

    @Test
    void linearAsksForRemainingDividedByDaysLeft() throws Exception {
        ForecastStrategy linear = new LinearPaceStrategy();
        assertEquals(100.0, linear.calculateRequiredDailySaving(plan(), start.plusDays(1)), 0.001);
    }

    @Test
    void strictAsksFor15PercentMore() throws Exception {
        ForecastStrategy strict = new StrictBufferStrategy();
        assertEquals(115.0, strict.calculateRequiredDailySaving(plan(), start.plusDays(1)), 0.001);
    }

    @Test
    void sameCallGivesDifferentResultsPolymorphism() throws Exception {
        ForecastStrategy[] strategies = { new LinearPaceStrategy(), new StrictBufferStrategy() };
        double linear = strategies[0].calculateRequiredDailySaving(plan(), start.plusDays(1));
        double strict = strategies[1].calculateRequiredDailySaving(plan(), start.plusDays(1));
        assertTrue(strict > linear);
    }

    @Test
    void behindScheduleWhenSavedLessThanExpected() throws Exception {
        // after 5 of 10 days, 500 is expected; only 100 is saved
        assertTrue(new LinearPaceStrategy().isBehindSchedule(plan(), start.plusDays(5)));
        // on the first day nobody can be behind yet
        assertFalse(new LinearPaceStrategy().isBehindSchedule(plan(), start));
    }
}
