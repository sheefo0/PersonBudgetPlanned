package model;

import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class BudgetAccountTest {

    private BudgetAccount account;
    private final LocalDate today = LocalDate.of(2026, 12, 13);

    @BeforeEach
    void setUp() {
        // runs before EVERY test, so each test starts with a fresh, empty account
        account = new BudgetAccount("Test", new ArrayList<>(), new ArrayList<>());
    }

    @Test
    void depositIncreasesTotalBalance() throws Exception {
        account.addTransaction(new Deposit(1, 5000, today, "Salary", ""));
        assertEquals(5000.0, account.getTotalBalance(), 0.001);
    }

    @Test
    void withdrawalReducesTotalBalance() throws Exception {
        account.addTransaction(new Deposit(1, 5000, today, "Salary", ""));
        account.addTransaction(new Withdrawal(2, 1200, today, "Food", ""));
        assertEquals(3800.0, account.getTotalBalance(), 0.001);
    }

    @Test
    void zeroOrNegativeAmountIsRejected() {
        assertThrows(InvalidAmountException.class, () -> new Deposit(1, 0, today, "x", ""));
        assertThrows(InvalidAmountException.class, () -> new Withdrawal(1, -50, today, "x", ""));
    }

    @Test
    void allocatingMovesMoneyFromAvailableToReserved() throws Exception {
        account.addTransaction(new Deposit(1, 10000, today, "Salary", ""));
        account.addSavingPlan(new SavingsPlan(1, "Laptop", 20000, today, today.plusMonths(6)));
        account.allocateToPlan(1, 2500);

        assertEquals(10000.0, account.getTotalBalance(), 0.001);
        assertEquals(2500.0, account.getReservedBalance(), 0.001);
        assertEquals(7500.0, account.getAvailableBalance(), 0.001);
    }

    @Test
    void reservedMoneyCannotBeWithdrawn() throws Exception {
        account.addTransaction(new Deposit(1, 5000, today, "Salary", ""));
        account.addSavingPlan(new SavingsPlan(1, "Car", 10000, today, today.plusYears(1)));
        account.allocateToPlan(1, 4000);            // only 1000 is still free

        Withdrawal tooBig = new Withdrawal(2, 2000, today, "Shopping", "");
        assertThrows(InsufficientFundsException.class, () -> account.addTransaction(tooBig));
        assertEquals(1000.0, account.getAvailableBalance(), 0.001);   // nothing changed
    }

    @Test
    void allocatingMoreThanAvailableIsRejected() throws Exception {
        account.addTransaction(new Deposit(1, 1000, today, "Salary", ""));
        account.addSavingPlan(new SavingsPlan(1, "Trip", 3000, today, today.plusMonths(3)));
        assertThrows(InsufficientFundsException.class, () -> account.allocateToPlan(1, 5000));
    }

    @Test
    void unknownPlanIdIsRejected() throws Exception {
        account.addTransaction(new Deposit(1, 1000, today, "Salary", ""));
        assertThrows(IllegalArgumentException.class, () -> account.allocateToPlan(9, 100));
    }

    @Test
    void transactionListCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> account.getTransactions().clear());
    }
}
