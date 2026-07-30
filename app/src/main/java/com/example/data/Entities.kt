package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String = "USER_101",
    val fullName: String = "Ajay Sharma",
    val phone: String = "+91 98765 43210",
    val email: String = "ajay.sharma@example.com",
    val isAuthenticated: Boolean = true,
    val isBiometricEnabled: Boolean = true,
    val membershipTier: String = "Gold Priority Client"
)

@Entity(tableName = "policies")
data class PolicyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val policyNumber: String,
    val insurerName: String,
    val policyType: String, // Health, Life, Motor, Travel, Property
    val policyHolderName: String,
    val sumInsured: Double,
    val annualPremium: Double,
    val dueDate: String,
    val documentUriName: String,
    val status: String, // Active, Renewal Due, Claimed
    val benefitsSummary: String
)

@Entity(tableName = "comparison_plans")
data class ComparisonPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val providerName: String,
    val planName: String,
    val category: String, // Health, Life, Motor, Travel
    val minAge: Int,
    val maxAge: Int,
    val sumInsuredOptionsCsv: String,
    val startingPremium: Double,
    val claimSettlementRatio: Double,
    val keyBenefitsCsv: String,
    val exclusionsCsv: String,
    val ridersCsv: String,
    val rating: Double,
    val isPopular: Boolean = false
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val transactionId: String,
    val serviceType: String,
    val consultationFee: Double,
    val gstAmount: Double,
    val totalPaid: Double,
    val timestamp: Long,
    val paymentMode: String,
    val invoiceNumber: String,
    val status: String = "SUCCESS"
)

@Entity(tableName = "claim_tickets")
data class ClaimTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketId: String,
    val policyNumber: String,
    val category: String,
    val description: String,
    val status: String = "OPEN", // OPEN, IN_PROGRESS, RESOLVED
    val dateCreated: String
)
