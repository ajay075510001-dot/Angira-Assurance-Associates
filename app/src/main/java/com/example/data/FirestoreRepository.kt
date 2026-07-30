package com.example.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreRepository {

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun savePolicyToFirestore(policy: PolicyEntity) = withContext(Dispatchers.IO) {
        try {
            val db = firestore ?: return@withContext
            val map = hashMapOf(
                "policyNumber" to policy.policyNumber,
                "insurerName" to policy.insurerName,
                "policyType" to policy.policyType,
                "policyHolderName" to policy.policyHolderName,
                "sumInsured" to policy.sumInsured,
                "annualPremium" to policy.annualPremium,
                "dueDate" to policy.dueDate,
                "status" to policy.status,
                "benefitsSummary" to policy.benefitsSummary,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("policies")
                .document(policy.policyNumber)
                .set(map)
                .await()
        } catch (e: Exception) {
            // Ignore if Firestore isn't connected or in offline mode
        }
    }

    suspend fun saveClaimTicketToFirestore(ticket: ClaimTicketEntity) = withContext(Dispatchers.IO) {
        try {
            val db = firestore ?: return@withContext
            val map = hashMapOf(
                "ticketId" to ticket.ticketId,
                "policyNumber" to ticket.policyNumber,
                "category" to ticket.category,
                "description" to ticket.description,
                "status" to ticket.status,
                "dateCreated" to ticket.dateCreated,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("claim_tickets")
                .document(ticket.ticketId)
                .set(map)
                .await()
        } catch (e: Exception) {
            // Ignore offline
        }
    }

    suspend fun saveChatMessageToFirestore(msg: ChatMessage) = withContext(Dispatchers.IO) {
        try {
            val db = firestore ?: return@withContext
            val map = hashMapOf(
                "id" to msg.id,
                "sender" to msg.sender,
                "text" to msg.text,
                "timestamp" to msg.timestamp,
                "modelUsed" to (msg.modelUsed ?: ""),
                "videoUrl" to (msg.videoUrl ?: "")
            )
            db.collection("chat_history")
                .document(msg.id)
                .set(map)
                .await()
        } catch (e: Exception) {
            // Ignore offline
        }
    }
}
