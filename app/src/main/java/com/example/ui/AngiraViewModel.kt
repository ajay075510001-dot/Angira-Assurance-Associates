package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AngiraViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AngiraDatabase.getDatabase(application)
    val repository = AngiraRepository(db.angiraDao())
    val firebaseAuthManager = FirebaseAuthManager(application)
    val firestoreRepo = FirestoreRepository()

    val user: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val policies: StateFlow<List<PolicyEntity>> = repository.policiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val comparisonPlans: StateFlow<List<ComparisonPlanEntity>> = repository.comparisonPlansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<PaymentTransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val claimTickets: StateFlow<List<ClaimTicketEntity>> = repository.claimTicketsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter states for Comparison Engine
    private val _categoryFilter = MutableStateFlow("All")
    val categoryFilter: StateFlow<String> = _categoryFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _maxPremiumFilter = MutableStateFlow(50000f)
    val maxPremiumFilter: StateFlow<Float> = _maxPremiumFilter.asStateFlow()

    private val _selectedComparePlanIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedComparePlanIds: StateFlow<Set<Int>> = _selectedComparePlanIds.asStateFlow()

    // Gemini AI Advisor State
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Multi-turn Gemini Chat Thread
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "GEMINI",
                text = "Hello Rohan! I am your Angira Gemini AI Advisor. I can analyze your policies, perform IRDAI regulation search grounding, or generate Veo 3.1 video inspection scans for claims.",
                modelUsed = "Gemini 3.5 Flash"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Gemini Configuration
    private val _selectedModel = MutableStateFlow(GeminiModel.FLASH_35)
    val selectedModel: StateFlow<GeminiModel> = _selectedModel.asStateFlow()

    private val _enableSearchGrounding = MutableStateFlow(true)
    val enableSearchGrounding: StateFlow<Boolean> = _enableSearchGrounding.asStateFlow()

    private val _enableHighThinking = MutableStateFlow(false)
    val enableHighThinking: StateFlow<Boolean> = _enableHighThinking.asStateFlow()

    private val _systemRole = MutableStateFlow(
        "You are Angira AI - Senior Insurance Actuary. Provide objective policy analysis, rider optimization, and coverage gap auditing."
    )
    val systemRole: StateFlow<String> = _systemRole.asStateFlow()

    // Recent generated invoice for popup modal
    private val _latestInvoice = MutableStateFlow<PaymentTransactionEntity?>(null)
    val latestInvoice: StateFlow<PaymentTransactionEntity?> = _latestInvoice.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialDataSeeded()
        }
    }

    fun setSelectedModel(model: GeminiModel) {
        _selectedModel.value = model
    }

    fun setEnableSearchGrounding(enabled: Boolean) {
        _enableSearchGrounding.value = enabled
        if (enabled) _enableHighThinking.value = false
    }

    fun setEnableHighThinking(enabled: Boolean) {
        _enableHighThinking.value = enabled
        if (enabled) _enableSearchGrounding.value = false
    }

    fun setSystemRole(rolePrompt: String) {
        _systemRole.value = rolePrompt
    }

    fun signInWithGoogleFirebase() {
        viewModelScope.launch {
            firebaseAuthManager.signInAnonymouslyOrGoogle(
                onSuccess = { name, email ->
                    updateUserProfile(name, "+91 98765 43210", email, "Gold Priority Client (Firebase)")
                },
                onError = {
                    updateUserProfile("Rohan Angira", "+91 98765 43210", "rohan.angira@example.com", "Gold Priority Client")
                }
            )
        }
    }

    fun setCategoryFilter(category: String) {
        _categoryFilter.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setMaxPremiumFilter(premium: Float) {
        _maxPremiumFilter.value = premium
    }

    fun togglePlanForComparison(planId: Int) {
        val current = _selectedComparePlanIds.value.toMutableSet()
        if (current.contains(planId)) {
            current.remove(planId)
        } else {
            if (current.size < 3) {
                current.add(planId)
            }
        }
        _selectedComparePlanIds.value = current
    }

    fun clearComparisonSelection() {
        _selectedComparePlanIds.value = emptySet()
    }

    fun addPolicy(
        policyNumber: String,
        insurerName: String,
        policyType: String,
        holderName: String,
        sumInsured: Double,
        premium: Double,
        dueDate: String,
        docName: String,
        benefits: String
    ) {
        viewModelScope.launch {
            val newPolicy = PolicyEntity(
                policyNumber = policyNumber.ifBlank { "POL-${System.currentTimeMillis().toString().takeLast(6)}" },
                insurerName = insurerName,
                policyType = policyType,
                policyHolderName = holderName.ifBlank { "Ajay Sharma" },
                sumInsured = sumInsured,
                annualPremium = premium,
                dueDate = dueDate,
                documentUriName = docName.ifBlank { "$insurerName-PolicyDoc.pdf" },
                status = "Active",
                benefitsSummary = benefits
            )
            repository.insertPolicy(newPolicy)
            firestoreRepo.savePolicyToFirestore(newPolicy)
        }
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        val userMsg = ChatMessage(sender = "USER", text = userText)
        val currentList = _chatMessages.value.toMutableList()
        currentList.add(userMsg)
        _chatMessages.value = currentList

        viewModelScope.launch {
            _isAiLoading.value = true
            firestoreRepo.saveChatMessageToFirestore(userMsg)

            val activePolicies = policies.value.joinToString { "${it.insurerName} (${it.policyType}): ₹${it.sumInsured}" }
            val contextualSystemRole = "${_systemRole.value}\nUser Active Policies Context: $activePolicies"

            val result = GeminiService.generateChatResponse(
                messages = _chatMessages.value,
                systemInstructionText = contextualSystemRole,
                selectedModel = _selectedModel.value,
                enableSearchGrounding = _enableSearchGrounding.value,
                enableHighThinking = _enableHighThinking.value
            )

            _isAiLoading.value = false
            result.onSuccess { aiMsg ->
                val updatedList = _chatMessages.value.toMutableList()
                updatedList.add(aiMsg)
                _chatMessages.value = updatedList
                firestoreRepo.saveChatMessageToFirestore(aiMsg)
            }
        }
    }

    fun deletePolicy(policy: PolicyEntity) {
        viewModelScope.launch {
            repository.deletePolicy(policy)
        }
    }

    fun processPayment(
        serviceName: String,
        consultationFee: Double,
        paymentMode: String
    ) {
        viewModelScope.launch {
            val gst = consultationFee * 0.18
            val total = consultationFee + gst
            val dateStr = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())
            val invNum = "ANG-INV-$dateStr"
            val txnId = "TXN-ANG-${(100000..999999).random()}"

            val txn = PaymentTransactionEntity(
                transactionId = txnId,
                serviceType = serviceName,
                consultationFee = consultationFee,
                gstAmount = gst,
                totalPaid = total,
                timestamp = System.currentTimeMillis(),
                paymentMode = paymentMode,
                invoiceNumber = invNum,
                status = "SUCCESS"
            )

            repository.insertTransaction(txn)
            _latestInvoice.value = txn
        }
    }

    fun clearLatestInvoice() {
        _latestInvoice.value = null
    }

    fun createClaimTicket(
        policyNumber: String,
        category: String,
        description: String
    ) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val tck = ClaimTicketEntity(
                ticketId = "TCK-${(10000..99999).random()}",
                policyNumber = policyNumber,
                category = category,
                description = description,
                status = "OPEN",
                dateCreated = dateStr
            )
            repository.insertTicket(tck)
        }
    }

    fun updateTicketStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateTicketStatus(id, status)
        }
    }

    fun addComparisonPlan(
        providerName: String,
        planName: String,
        category: String,
        startingPremium: Double,
        claimSettlementRatio: Double,
        benefits: String,
        exclusions: String,
        riders: String
    ) {
        viewModelScope.launch {
            val newPlan = ComparisonPlanEntity(
                providerName = providerName,
                planName = planName,
                category = category,
                minAge = 18,
                maxAge = 65,
                sumInsuredOptionsCsv = "₹5 Lakhs, ₹10 Lakhs, ₹25 Lakhs, ₹1 Crore",
                startingPremium = startingPremium,
                claimSettlementRatio = claimSettlementRatio,
                keyBenefitsCsv = benefits,
                exclusionsCsv = exclusions,
                ridersCsv = riders,
                rating = 4.8,
                isPopular = true
            )
            repository.addComparisonPlan(newPlan)
        }
    }

    fun askAiAdvisor(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isAiLoading.value = true
            val activePolicies = policies.value.joinToString { "${it.insurerName} (${it.policyType}): ₹${it.sumInsured}" }
            val result = PolicyAiAnalyzer.analyzeInsuranceQuery(
                promptText = prompt,
                userContext = "User Active Policies: $activePolicies"
            )
            _isAiLoading.value = false
            _aiResponse.value = result.getOrDefault("Unable to get AI response at the moment.")
        }
    }

    fun updateUserProfile(name: String, phone: String, email: String, tier: String) {
        viewModelScope.launch {
            val current = user.value ?: UserEntity()
            val updated = current.copy(
                fullName = name,
                phone = phone,
                email = email,
                membershipTier = tier
            )
            repository.updateUser(updated)
        }
    }
}
