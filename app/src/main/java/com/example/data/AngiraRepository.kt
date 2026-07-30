package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AngiraRepository(private val dao: AngiraDao) {

    val userFlow: Flow<UserEntity?> = dao.getUserFlow()
    val policiesFlow: Flow<List<PolicyEntity>> = dao.getAllPolicies()
    val comparisonPlansFlow: Flow<List<ComparisonPlanEntity>> = dao.getAllComparisonPlans()
    val transactionsFlow: Flow<List<PaymentTransactionEntity>> = dao.getAllTransactions()
    val claimTicketsFlow: Flow<List<ClaimTicketEntity>> = dao.getAllTickets()

    suspend fun ensureInitialDataSeeded() {
        // Seed default user if empty
        val existingUser = dao.getUserFlow().first()
        if (existingUser == null) {
            dao.insertUser(UserEntity())
        }

        // Seed default policies if empty
        val existingPolicies = dao.getAllPolicies().first()
        if (existingPolicies.isEmpty()) {
            dao.insertPolicy(
                PolicyEntity(
                    policyNumber = "HDFC-HLT-9821430",
                    insurerName = "HDFC ERGO Health",
                    policyType = "Health",
                    policyHolderName = "Ajay Sharma",
                    sumInsured = 1000000.0,
                    annualPremium = 14850.0,
                    dueDate = "2026-08-25",
                    documentUriName = "HDFC_Optima_Secure_Policy.pdf",
                    status = "Renewal Due",
                    benefitsSummary = "Cashless in 12,000+ Hospitals, 2x Restoration Benefit, Zero Copay"
                )
            )
            dao.insertPolicy(
                PolicyEntity(
                    policyNumber = "MAX-LIF-3382910",
                    insurerName = "Max Life Insurance",
                    policyType = "Life",
                    policyHolderName = "Ajay Sharma",
                    sumInsured = 10000000.0,
                    annualPremium = 28400.0,
                    dueDate = "2026-11-10",
                    documentUriName = "MaxLife_SmartSecure_Term.pdf",
                    status = "Active",
                    benefitsSummary = "₹1 Crore Term Cover, Terminal Illness Rider, Waiver of Premium"
                )
            )
            dao.insertPolicy(
                PolicyEntity(
                    policyNumber = "ICICI-MTR-7729104",
                    insurerName = "ICICI Lombard",
                    policyType = "Motor",
                    policyHolderName = "Ajay Sharma",
                    sumInsured = 850000.0,
                    annualPremium = 11200.0,
                    dueDate = "2026-09-02",
                    documentUriName = "ICICI_Lombard_CarComprehensive.pdf",
                    status = "Active",
                    benefitsSummary = "Comprehensive Zero Dep Cover, Roadside Assistance 24x7, Engine Protect"
                )
            )
        }

        // Seed comparison aggregator database if empty
        if (dao.getComparisonPlanCount() == 0) {
            val initialPlans = listOf(
                ComparisonPlanEntity(
                    providerName = "HDFC ERGO",
                    planName = "Optima Secure Health",
                    category = "Health",
                    minAge = 18,
                    maxAge = 65,
                    sumInsuredOptionsCsv = "₹5L, ₹10L, ₹25L, ₹1 Crore",
                    startingPremium = 12400.0,
                    claimSettlementRatio = 98.4,
                    keyBenefitsCsv = "Automatic 4x Cover Increase, Zero Copay, Cashless@Home Care, Consumables Covered",
                    exclusionsCsv = "Pre-existing illness 24 months wait, Cosmetic / Plastic surgery",
                    ridersCsv = "Critical Illness Rider (₹500/yr), Hospital Daily Cash",
                    rating = 4.9,
                    isPopular = true
                ),
                ComparisonPlanEntity(
                    providerName = "Star Health",
                    planName = "Comprehensive Health Insurance",
                    category = "Health",
                    minAge = 18,
                    maxAge = 75,
                    sumInsuredOptionsCsv = "₹5L, ₹10L, ₹20L, ₹50L",
                    startingPremium = 10800.0,
                    claimSettlementRatio = 97.2,
                    keyBenefitsCsv = "100% Reload of Sum Insured, Dental & Ophthalmic Cover, Bariatric Surgery",
                    exclusionsCsv = "30 days initial waiting period, Self-inflicted injuries",
                    ridersCsv = "Personal Accident Cover, Outpatient Care Add-on",
                    rating = 4.7,
                    isPopular = false
                ),
                ComparisonPlanEntity(
                    providerName = "Care Insurance",
                    planName = "Care Supreme Ultra",
                    category = "Health",
                    minAge = 18,
                    maxAge = 99,
                    sumInsuredOptionsCsv = "₹7L, ₹15L, ₹50L, ₹1 Crore",
                    startingPremium = 11500.0,
                    claimSettlementRatio = 96.8,
                    keyBenefitsCsv = "Unlimited Automatic Recharge, Cumulative Bonus Booster +50%, Global Coverage",
                    exclusionsCsv = "Hazardous sports injuries, Intentional harm",
                    ridersCsv = "Care Shield (No Claim Deduction), Instant Cover Rider",
                    rating = 4.8,
                    isPopular = true
                ),
                ComparisonPlanEntity(
                    providerName = "TATA AIG",
                    planName = "MedyCare Premier",
                    category = "Health",
                    minAge = 18,
                    maxAge = 65,
                    sumInsuredOptionsCsv = "₹10L, ₹25L, ₹50L",
                    startingPremium = 13200.0,
                    claimSettlementRatio = 99.1,
                    keyBenefitsCsv = "High Claim Settlement, Consumable Plus Guard, OPD Consultation Included",
                    exclusionsCsv = "Unproven medical treatments, Substance abuse",
                    ridersCsv = "Compassionate Travel Cover, Ayush Treatment Add-on",
                    rating = 4.9,
                    isPopular = true
                ),
                ComparisonPlanEntity(
                    providerName = "Max Life Insurance",
                    planName = "Smart Secure Plus Term",
                    category = "Life",
                    minAge = 18,
                    maxAge = 60,
                    sumInsuredOptionsCsv = "₹50L, ₹1 Crore, ₹2 Crore, ₹5 Crore",
                    startingPremium = 8400.0,
                    claimSettlementRatio = 99.6,
                    keyBenefitsCsv = "Immediate Terminal Illness Payout, Return of Premium Option, Special Female Discounts",
                    exclusionsCsv = "Suicide during 1st policy year",
                    ridersCsv = "Accidental Death Rider, Waiver of Premium, Critical Illness 64 Diseases",
                    rating = 4.9,
                    isPopular = true
                ),
                ComparisonPlanEntity(
                    providerName = "ICICI Prudential",
                    planName = "iProtect Smart Term",
                    category = "Life",
                    minAge = 18,
                    maxAge = 65,
                    sumInsuredOptionsCsv = "₹50L, ₹1 Crore, ₹2.5 Crore",
                    startingPremium = 9100.0,
                    claimSettlementRatio = 98.9,
                    keyBenefitsCsv = "Life Stage Upgrade (Marriage/Childbirth), Comprehensive Critical Illness Cover",
                    exclusionsCsv = "Aviation risks except commercial air crew",
                    ridersCsv = "Disability Rider, Income Benefit Add-on",
                    rating = 4.8,
                    isPopular = false
                ),
                ComparisonPlanEntity(
                    providerName = "Bajaj Allianz",
                    planName = "Drive Smart Motor Shield",
                    category = "Motor",
                    minAge = 18,
                    maxAge = 80,
                    sumInsuredOptionsCsv = "IDV Based (up to ₹20 Lakhs)",
                    startingPremium = 6500.0,
                    claimSettlementRatio = 98.0,
                    keyBenefitsCsv = "Zero Depreciation, Spot Cash Claims, Engine Protection, Key Replacement",
                    exclusionsCsv = "Driving without valid license, Drunk driving",
                    ridersCsv = "24x7 Roadside Assistance, Personal Belongings Cover",
                    rating = 4.7,
                    isPopular = false
                ),
                ComparisonPlanEntity(
                    providerName = "Bajaj Allianz",
                    planName = "Global Voyager Travel Shield",
                    category = "Travel",
                    minAge = 1,
                    maxAge = 85,
                    sumInsuredOptionsCsv = "$50,000, $100,000, $500,000",
                    startingPremium = 1450.0,
                    claimSettlementRatio = 97.5,
                    keyBenefitsCsv = "Loss of Passport, Emergency Medical Evacuation, Flight Delay Compensation",
                    exclusionsCsv = "Pre-existing conditions unless life-threatening",
                    ridersCsv = "Adventure Sports Cover, Trip Cancellation Add-on",
                    rating = 4.6,
                    isPopular = false
                )
            )
            dao.insertComparisonPlans(initialPlans)
        }

        // Seed initial payment transaction & claim ticket if empty
        val existingTxns = dao.getAllTransactions().first()
        if (existingTxns.isEmpty()) {
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            dao.insertTransaction(
                PaymentTransactionEntity(
                    transactionId = "TXN_ANGIRA_982103",
                    serviceType = "Angira Comprehensive Policy Audit & Tax Optimization Fee",
                    consultationFee = 1500.0,
                    gstAmount = 270.0,
                    totalPaid = 1770.0,
                    timestamp = System.currentTimeMillis() - 86400000L * 3,
                    paymentMode = "UPI - Google Pay",
                    invoiceNumber = "ANG-INV-2026-0042",
                    status = "SUCCESS"
                )
            )
        }

        val existingTickets = dao.getAllTickets().first()
        if (existingTickets.isEmpty()) {
            dao.insertTicket(
                ClaimTicketEntity(
                    ticketId = "TCK-88291",
                    policyNumber = "HDFC-HLT-9821430",
                    category = "Cashless Pre-Authorization Assistance",
                    description = "Requesting Angira desk support for cashless pre-auth approval at Max Healthcare Hospital.",
                    status = "IN_PROGRESS",
                    dateCreated = "2026-07-26"
                )
            )
        }
    }

    suspend fun insertPolicy(policy: PolicyEntity) = dao.insertPolicy(policy)
    suspend fun deletePolicy(policy: PolicyEntity) = dao.deletePolicy(policy)
    suspend fun insertTransaction(transaction: PaymentTransactionEntity) = dao.insertTransaction(transaction)
    suspend fun insertTicket(ticket: ClaimTicketEntity) = dao.insertTicket(ticket)
    suspend fun updateTicketStatus(id: Int, status: String) = dao.updateTicketStatus(id, status)
    suspend fun addComparisonPlan(plan: ComparisonPlanEntity) = dao.insertSingleComparisonPlan(plan)
    suspend fun updateUser(user: UserEntity) = dao.insertUser(user)
}
