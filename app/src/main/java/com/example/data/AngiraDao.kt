package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AngiraDao {

    // User Operations
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun getUserFlow(userId: String = "USER_101"): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Policies
    @Query("SELECT * FROM policies ORDER BY id DESC")
    fun getAllPolicies(): Flow<List<PolicyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: PolicyEntity)

    @Delete
    suspend fun deletePolicy(policy: PolicyEntity)

    // Comparison Plans
    @Query("SELECT * FROM comparison_plans")
    fun getAllComparisonPlans(): Flow<List<ComparisonPlanEntity>>

    @Query("SELECT COUNT(*) FROM comparison_plans")
    suspend fun getComparisonPlanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparisonPlans(plans: List<ComparisonPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleComparisonPlan(plan: ComparisonPlanEntity)

    // Payment Transactions
    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: PaymentTransactionEntity)

    // Claim Tickets
    @Query("SELECT * FROM claim_tickets ORDER BY id DESC")
    fun getAllTickets(): Flow<List<ClaimTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: ClaimTicketEntity)

    @Query("UPDATE claim_tickets SET status = :status WHERE id = :id")
    suspend fun updateTicketStatus(id: Int, status: String)
}
