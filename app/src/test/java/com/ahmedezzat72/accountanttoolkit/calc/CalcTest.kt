package com.ahmedezzat.accountanttoolkit

import com.ahmedezzat.accountanttoolkit.calc.Calc
import com.ahmedezzat.accountanttoolkit.calc.MonthEndChecklist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit tests for the pure calculation logic.
 * Run with: ./gradlew testDebugUnitTest  (after opening in Android Studio)
 */
class CalcTest {

    private val eps = 0.001

    // ---- Prime cost ---------------------------------------------------
    @Test
    fun primeCost_totalsAndPercents() {
        val r = Calc.primeCost(foodCost = 180_000.0, labourCost = 95_000.0, sales = 450_000.0)
        assertEquals(275_000.0, r.total, eps)
        assertEquals(61.11, r.percentOfSales!!, eps)
        assertEquals(40.0, r.foodPercent!!, eps)
        assertEquals(21.11, r.labourPercent!!, eps)
        assertEquals(175_000.0, r.remainingAfterPrime, eps)
    }

    @Test
    fun primeCost_zeroSalesGivesNullPercents() {
        val r = Calc.primeCost(100.0, 50.0, 0.0)
        assertEquals(150.0, r.total, eps)
        assertNull(r.percentOfSales)
    }

    // ---- Break-even ---------------------------------------------------
    @Test
    fun breakEven_unitsAndRevenue() {
        val r = Calc.breakEven(fixedCosts = 60_000.0, pricePerUnit = 250.0, variableCostPerUnit = 150.0)!!
        assertEquals(100.0, r.contributionPerUnit, eps)
        assertEquals(40.0, r.contributionRatioPercent, eps)
        assertEquals(600L, r.unitsRoundedUp)
        assertEquals(150_000.0, r.revenueAtBreakEven, eps)
    }

    @Test
    fun breakEven_roundsUnitsUp() {
        val r = Calc.breakEven(1_000.0, 90.0, 60.0)!!
        assertEquals(33.33, r.unitsExact, eps)
        assertEquals(34L, r.unitsRoundedUp)
    }

    @Test
    fun breakEven_impossibleWhenNoContribution() {
        assertNull(Calc.breakEven(10_000.0, 100.0, 100.0))
        assertNull(Calc.breakEven(10_000.0, 90.0, 120.0))
    }

    // ---- Depreciation -------------------------------------------------
    @Test
    fun depreciation_straightLineSchedule() {
        val r = Calc.straightLineDepreciation(cost = 120_000.0, salvageValue = 20_000.0, lifeYears = 5)!!
        assertEquals(100_000.0, r.depreciableAmount, eps)
        assertEquals(20_000.0, r.annualCharge, eps)
        assertEquals(1_666.67, r.monthlyCharge, eps)
        assertEquals(5, r.schedule.size)
        assertEquals(20_000.0, r.schedule.last().netBookValue, eps)
        assertEquals(100_000.0, r.schedule.last().accumulated, eps)
    }

    @Test
    fun depreciation_roundingAbsorbedInLastYear() {
        val r = Calc.straightLineDepreciation(10_000.0, 0.0, 3)!!
        assertEquals(3_333.33, r.annualCharge, eps)
        assertEquals(3_333.34, r.schedule.last().charge, eps)
        assertEquals(0.0, r.schedule.last().netBookValue, eps)
    }

    @Test
    fun depreciation_invalidInput() {
        assertNull(Calc.straightLineDepreciation(10_000.0, 12_000.0, 5))
        assertNull(Calc.straightLineDepreciation(10_000.0, 0.0, 0))
    }

    // ---- Loan ---------------------------------------------------------
    @Test
    fun loan_zeroRateSplitsEvenly() {
        val r = Calc.loan(principal = 12_000.0, annualRatePercent = 0.0, months = 12)!!
        assertEquals(1_000.0, r.monthlyPayment, eps)
        assertEquals(12_000.0, r.totalPaid, eps)
        assertEquals(0.0, r.totalInterest, eps)
        assertEquals(0.0, r.schedule.last().balanceAfter, eps)
    }

    @Test
    fun loan_annuityPaymentAndScheduleClosesAtZero() {
        // 100,000 EGP, 18% nominal annual, 24 months -> 4,992.41 / month.
        val r = Calc.loan(100_000.0, 18.0, 24)!!
        assertEquals(4_992.41, r.monthlyPayment, 0.01)
        assertEquals(24, r.schedule.size)
        assertEquals(0.0, r.schedule.last().balanceAfter, eps)
        assertEquals(r.totalPaid - 100_000.0, r.totalInterest, eps)
        assertTrue(r.totalInterest > 0.0)
        // Principal parts must repay exactly the principal.
        assertEquals(100_000.0, r.schedule.sumOf { it.principalPart }, 0.01)
    }

    @Test
    fun loan_invalidInput() {
        assertNull(Calc.loan(0.0, 10.0, 12))
        assertNull(Calc.loan(10_000.0, 10.0, 0))
        assertNull(Calc.loan(10_000.0, -1.0, 12))
    }

    // ---- Cash count ---------------------------------------------------
    @Test
    fun cashCount_totalsPiecesAndDifference() {
        val r = Calc.cashCount(mapOf(200.0 to 10, 100.0 to 5, 50.0 to 4, 0.5 to 6))
        assertEquals(2_703.0, r.total, eps)
        assertEquals(25, r.pieces)
        assertEquals(-7.0, Calc.cashDifference(counted = 2_703.0, expected = 2_710.0), eps)
        assertEquals(0.0, Calc.cashDifference(500.0, 500.0), eps)
    }

    @Test
    fun cashCount_emptyIsZero() {
        val r = Calc.cashCount(emptyMap())
        assertEquals(0.0, r.total, eps)
        assertEquals(0, r.pieces)
        assertEquals(Calc.egpDenominations.size, r.lines.size)
    }

    // ---- Journal balance ----------------------------------------------
    @Test
    fun journal_balancedEntry() {
        val r = Calc.journalBalance(
            listOf(
                Calc.JournalLine("مصروف إيجار", debit = 15_000.0, credit = 0.0),
                Calc.JournalLine("الخزينة", debit = 0.0, credit = 15_000.0)
            )
        )
        assertTrue(r.isBalanced)
        assertEquals(0.0, r.difference, eps)
    }

    @Test
    fun journal_unbalancedAndSmells() {
        val r = Calc.journalBalance(
            listOf(
                Calc.JournalLine("مشتريات", debit = 8_000.0, credit = 0.0),
                Calc.JournalLine("الموردون", debit = 0.0, credit = 7_500.0),
                Calc.JournalLine("حساب وسيط", debit = 100.0, credit = 100.0),
                Calc.JournalLine("", debit = 0.0, credit = 0.0)
            )
        )
        assertFalse(r.isBalanced)
        assertEquals(500.0, r.difference, eps)
        assertEquals(1, r.linesWithBothSides)
        assertEquals(1, r.emptyLines)
    }

    @Test
    fun journal_emptyIsNotBalanced() {
        assertFalse(Calc.journalBalance(emptyList()).isBalanced)
    }

    // ---- Checklist ----------------------------------------------------
    @Test
    fun checklist_hasSectionsAndProgress() {
        assertTrue(MonthEndChecklist.sections.isNotEmpty())
        assertEquals(24, MonthEndChecklist.totalItems)
        assertEquals(0, MonthEndChecklist.progressPercent(0))
        assertEquals(50, MonthEndChecklist.progressPercent(12))
        assertEquals(100, MonthEndChecklist.progressPercent(24))
    }
}
