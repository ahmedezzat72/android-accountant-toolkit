package com.ahmedezzat.accountanttoolkit.calc

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.round

/**
 * Pure calculation logic for the Accountant Toolkit.
 *
 * No Android/Compose imports here on purpose: every function is a plain
 * input -> result transformation so it can be unit-tested on the JVM
 * (see CalcTest) and reused from any screen. All money values are in EGP
 * unless stated otherwise; percentages are returned as plain numbers
 * (e.g. 62.5 means 62.5%).
 */
object Calc {

    /** Round to 2 decimals (piastres), half-up for positive values. */
    fun money2(value: Double): Double = round(value * 100.0) / 100.0

    // ------------------------------------------------------------------
    // 1) Prime cost (restaurants / F&B): food cost + direct labour
    // ------------------------------------------------------------------
    data class PrimeCostResult(
        val total: Double,
        val percentOfSales: Double?,   // null when sales == 0
        val foodPercent: Double?,
        val labourPercent: Double?,
        val remainingAfterPrime: Double
    )

    fun primeCost(foodCost: Double, labourCost: Double, sales: Double): PrimeCostResult {
        val total = money2(foodCost + labourCost)
        fun pct(part: Double): Double? =
            if (sales == 0.0) null else money2(part / sales * 100.0)
        return PrimeCostResult(
            total = total,
            percentOfSales = pct(total),
            foodPercent = pct(foodCost),
            labourPercent = pct(labourCost),
            remainingAfterPrime = money2(sales - total)
        )
    }

    // ------------------------------------------------------------------
    // 2) Break-even point
    // ------------------------------------------------------------------
    data class BreakEvenResult(
        val contributionPerUnit: Double,
        val contributionRatioPercent: Double,
        val unitsExact: Double,
        val unitsRoundedUp: Long,
        val revenueAtBreakEven: Double
    )

    /**
     * Returns null when the unit contribution is zero or negative
     * (price <= variable cost): break-even can never be reached.
     */
    fun breakEven(
        fixedCosts: Double,
        pricePerUnit: Double,
        variableCostPerUnit: Double
    ): BreakEvenResult? {
        val contribution = pricePerUnit - variableCostPerUnit
        if (contribution <= 0.0 || pricePerUnit <= 0.0 || fixedCosts < 0.0) return null
        val unitsExact = fixedCosts / contribution
        val unitsUp = ceil(unitsExact).toLong()
        return BreakEvenResult(
            contributionPerUnit = money2(contribution),
            contributionRatioPercent = money2(contribution / pricePerUnit * 100.0),
            unitsExact = money2(unitsExact),
            unitsRoundedUp = unitsUp,
            revenueAtBreakEven = money2(unitsUp * pricePerUnit)
        )
    }

    // ------------------------------------------------------------------
    // 3) Straight-line depreciation
    // ------------------------------------------------------------------
    data class DepreciationYear(
        val year: Int,
        val charge: Double,
        val accumulated: Double,
        val netBookValue: Double
    )

    data class DepreciationResult(
        val depreciableAmount: Double,
        val annualCharge: Double,
        val monthlyCharge: Double,
        val schedule: List<DepreciationYear>
    )

    /** Returns null for invalid input (life <= 0, salvage > cost, negatives). */
    fun straightLineDepreciation(
        cost: Double,
        salvageValue: Double,
        lifeYears: Int
    ): DepreciationResult? {
        if (lifeYears <= 0 || cost < 0.0 || salvageValue < 0.0 || salvageValue > cost) return null
        val depreciable = money2(cost - salvageValue)
        val annual = money2(depreciable / lifeYears)
        val schedule = (1..lifeYears).map { year ->
            // Last year absorbs rounding so accumulated ends exactly at depreciable.
            val accumulated =
                if (year == lifeYears) depreciable else money2(annual * year)
            val charge =
                if (year == lifeYears) money2(depreciable - annual * (lifeYears - 1)) else annual
            DepreciationYear(
                year = year,
                charge = charge,
                accumulated = accumulated,
                netBookValue = money2(cost - accumulated)
            )
        }
        return DepreciationResult(
            depreciableAmount = depreciable,
            annualCharge = annual,
            monthlyCharge = money2(annual / 12.0),
            schedule = schedule
        )
    }

    // ------------------------------------------------------------------
    // 4) Loan / instalment payment (annuity) + amortisation schedule
    // ------------------------------------------------------------------
    data class AmortisationRow(
        val month: Int,
        val payment: Double,
        val interest: Double,
        val principalPart: Double,
        val balanceAfter: Double
    )

    data class LoanResult(
        val monthlyPayment: Double,
        val totalPaid: Double,
        val totalInterest: Double,
        val schedule: List<AmortisationRow>
    )

    /**
     * Fixed monthly payment for [principal] over [months] at a nominal
     * [annualRatePercent]. A 0% rate simply splits the principal evenly.
     * Returns null for invalid input. The final row absorbs rounding so
     * the closing balance is exactly 0.00.
     */
    fun loan(principal: Double, annualRatePercent: Double, months: Int): LoanResult? {
        if (principal <= 0.0 || months <= 0 || annualRatePercent < 0.0) return null
        val r = annualRatePercent / 100.0 / 12.0
        val rawPayment =
            if (r == 0.0) principal / months
            else principal * r / (1.0 - (1.0 + r).pow(-months))
        val payment = money2(rawPayment)

        var balance = money2(principal)
        val rows = mutableListOf<AmortisationRow>()
        for (month in 1..months) {
            val interest = money2(balance * r)
            val isLast = month == months
            val principalPart = if (isLast) balance else money2(payment - interest)
            val actualPayment = money2(principalPart + interest)
            balance = money2(balance - principalPart)
            rows += AmortisationRow(month, actualPayment, interest, principalPart, balance)
        }
        val totalPaid = money2(rows.sumOf { it.payment })
        return LoanResult(
            monthlyPayment = payment,
            totalPaid = totalPaid,
            totalInterest = money2(totalPaid - principal),
            schedule = rows
        )
    }

    // ------------------------------------------------------------------
    // 5) Cash count by denomination
    // ------------------------------------------------------------------
    data class CashLine(val denomination: Double, val count: Int) {
        val subtotal: Double get() = money2(denomination * count)
    }

    data class CashCountResult(
        val total: Double,
        val pieces: Int,
        val lines: List<CashLine>
    )

    /** Egyptian pound denominations, largest first (notes then coins). */
    val egpDenominations: List<Double> =
        listOf(200.0, 100.0, 50.0, 20.0, 10.0, 5.0, 1.0, 0.5, 0.25)

    fun cashCount(counts: Map<Double, Int>): CashCountResult {
        val lines = egpDenominations.map { denom ->
            CashLine(denom, (counts[denom] ?: 0).coerceAtLeast(0))
        }
        return CashCountResult(
            total = money2(lines.sumOf { it.subtotal }),
            pieces = lines.sumOf { it.count },
            lines = lines
        )
    }

    /** Difference between counted cash and the expected (book) amount. */
    fun cashDifference(counted: Double, expected: Double): Double =
        money2(counted - expected)

    // ------------------------------------------------------------------
    // 6) Journal entry debit/credit balance checker
    // ------------------------------------------------------------------
    data class JournalLine(val account: String, val debit: Double, val credit: Double)

    data class JournalResult(
        val totalDebit: Double,
        val totalCredit: Double,
        val difference: Double,       // debit - credit
        val isBalanced: Boolean,
        val linesWithBothSides: Int,  // data-entry smell: debit AND credit > 0
        val emptyLines: Int
    )

    fun journalBalance(lines: List<JournalLine>): JournalResult {
        val totalDebit = money2(lines.sumOf { it.debit })
        val totalCredit = money2(lines.sumOf { it.credit })
        val difference = money2(totalDebit - totalCredit)
        return JournalResult(
            totalDebit = totalDebit,
            totalCredit = totalCredit,
            difference = difference,
            // Half a piastre tolerance for typed/rounded inputs.
            isBalanced = abs(difference) < 0.005 && totalDebit > 0.0,
            linesWithBothSides = lines.count { it.debit > 0.0 && it.credit > 0.0 },
            emptyLines = lines.count { it.debit == 0.0 && it.credit == 0.0 }
        )
    }
}
