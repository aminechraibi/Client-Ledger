package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppPreferences
import com.example.data.Client
import com.example.data.ClientWithBalance
import com.example.data.FinanceRepository
import com.example.data.Operation
import com.example.data.UserPreferences
import com.example.util.FinanceExportHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(database.appDao())
    private val appPreferences = AppPreferences(application)

    // Persisted user preferences (defaults to Light theme, USD, MMM dd, yyyy)
    val userPreferences: StateFlow<UserPreferences> = appPreferences.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    init {
        viewModelScope.launch {
            val prefs = appPreferences.userPreferencesFlow.first()
            if (!prefs.sampleDataSeeded && database.appDao().getClientCount() == 0) {
                insertSampleRecords()
                appPreferences.setSampleDataSeeded(true)
            }
        }
    }

    // Search query for filtering clients
    val clientSearchQuery = MutableStateFlow("")

    // List of all operations
    val allOperations: StateFlow<List<Operation>> = repository.allOperations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Raw clients with balances from repository
    private val rawClientsWithBalances = repository.clientsWithBalances

    // Filtered clients with balances based on search query
    val clientsWithBalances: StateFlow<List<ClientWithBalance>> = combine(
        rawClientsWithBalances,
        clientSearchQuery
    ) { clients, query ->
        if (query.isBlank()) {
            clients
        } else {
            clients.filter { it.client.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard metrics
    val totalOwedByMe: StateFlow<Double> = rawClientsWithBalances
        .combine(flowOf(Unit)) { clients, _ ->
            clients.filter { it.balance > 0 }.sumOf { it.balance }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalOwedToMe: StateFlow<Double> = rawClientsWithBalances
        .combine(flowOf(Unit)) { clients, _ ->
            clients.filter { it.balance < 0 }.sumOf { -it.balance }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Filters for Operations (Reports, History search, Date Ranges)
    val operationSearchQuery = MutableStateFlow("")
    val filterType = MutableStateFlow("ALL") // "ALL", "GIVEN", "RECEIVED"
    val filterStartDate = MutableStateFlow<Long?>(null)
    val filterEndDate = MutableStateFlow<Long?>(null)

    // Combined stream of filtered operations across ALL clients for central logs report
    val filteredOperations: StateFlow<List<Operation>> = combine(
        repository.allOperations,
        operationSearchQuery,
        filterType,
        filterStartDate,
        filterEndDate
    ) { ops, query, type, start, end ->
        ops.filter { op ->
            val matchesQuery = query.isBlank() || op.notes.contains(query, ignoreCase = true)
            val matchesType = type == "ALL" || op.type == type
            val matchesStart = start == null || op.date >= start
            val matchesEnd = end == null || op.date <= end
            matchesQuery && matchesType && matchesStart && matchesEnd
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Map of client IDs to Clients for fast lookups
    val clientsMap: StateFlow<Map<Int, Client>> = repository.allClients
        .combine(flowOf(Unit)) { list, _ ->
            list.associateBy { it.id }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Selected client for the profile route
    val selectedClientId = MutableStateFlow<Int?>(null)

    val selectedClientOperations: StateFlow<List<Operation>> = selectedClientId
        .flatMapLatest { id ->
            if (id != null) repository.getOperationsForClient(id) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered selected client operations
    val selectedClientFilteredOperations: StateFlow<List<Operation>> = combine(
        selectedClientOperations,
        operationSearchQuery,
        filterType,
        filterStartDate,
        filterEndDate
    ) { ops, query, type, start, end ->
        ops.filter { op ->
            val matchesQuery = query.isBlank() || op.notes.contains(query, ignoreCase = true)
            val matchesType = type == "ALL" || op.type == type
            val matchesStart = start == null || op.date >= start
            val matchesEnd = end == null || op.date <= end
            matchesQuery && matchesType && matchesStart && matchesEnd
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Operations for current client metrics
    val selectedClientGivenTotal: StateFlow<Double> = selectedClientOperations
        .combine(flowOf(Unit)) { ops, _ ->
            ops.filter { it.type == "GIVEN" }.sumOf { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val selectedClientReceivedTotal: StateFlow<Double> = selectedClientOperations
        .combine(flowOf(Unit)) { ops, _ ->
            ops.filter { it.type == "RECEIVED" }.sumOf { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val selectedClientBalance: StateFlow<Double> = selectedClientOperations
        .combine(flowOf(Unit)) { ops, _ ->
            val given = ops.filter { it.type == "GIVEN" }.sumOf { it.amount }
            val rec = ops.filter { it.type == "RECEIVED" }.sumOf { it.amount }
            given - rec
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Back up and Restore feedback
    val backupRestoreStatus = MutableStateFlow<String?>(null)

    // --- Preference Actions ---

    fun setThemeMode(mode: String) {
        viewModelScope.launch { appPreferences.setThemeMode(mode) }
    }

    fun setCurrencyCode(code: String) {
        viewModelScope.launch { appPreferences.setCurrencyCode(code) }
    }

    fun setDateFormat(pattern: String) {
        viewModelScope.launch { appPreferences.setDateFormat(pattern) }
    }

    fun setShowDecimals(show: Boolean) {
        viewModelScope.launch { appPreferences.setShowDecimals(show) }
    }

    fun setDefaultOperationType(type: String) {
        viewModelScope.launch { appPreferences.setDefaultOperationType(type) }
    }

    fun setRecentOperationsLimit(limit: Int) {
        viewModelScope.launch { appPreferences.setRecentOperationsLimit(limit) }
    }

    // --- Client & Operation Actions ---

    fun insertClient(name: String, phone: String, email: String, notes: String) {
        viewModelScope.launch {
            repository.insertClient(
                Client(name = name, phone = phone, email = email, notes = notes)
            )
        }
    }

    fun updateClient(client: Client) {
        viewModelScope.launch {
            repository.updateClient(client)
        }
    }

    fun deleteClient(client: Client) {
        viewModelScope.launch {
            repository.deleteClient(client)
            if (selectedClientId.value == client.id) {
                selectedClientId.value = null
            }
        }
    }

    fun insertOperation(clientId: Int, date: Long, amount: Double, type: String, notes: String, attachmentPath: String?) {
        viewModelScope.launch {
            repository.insertOperation(
                Operation(
                    clientId = clientId,
                    date = date,
                    amount = amount,
                    type = type,
                    notes = notes,
                    attachmentPath = attachmentPath
                )
            )
        }
    }

    fun updateOperation(operation: Operation) {
        viewModelScope.launch {
            repository.updateOperation(operation)
        }
    }

    fun deleteOperation(operation: Operation) {
        viewModelScope.launch {
            repository.deleteOperation(operation)
        }
    }

    fun clearFilters() {
        operationSearchQuery.value = ""
        filterType.value = "ALL"
        filterStartDate.value = null
        filterEndDate.value = null
    }

    fun clearAllData() {
        viewModelScope.launch {
            try {
                database.appDao().clearAllClients()
                appPreferences.setSampleDataSeeded(true)
                selectedClientId.value = null
                backupRestoreStatus.value = "All ledger data cleared."
            } catch (e: Exception) {
                backupRestoreStatus.value = "Failed to clear data: ${e.message}"
            }
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            try {
                insertSampleRecords()
                appPreferences.setSampleDataSeeded(true)
                backupRestoreStatus.value = "Sample data added!"
            } catch (e: Exception) {
                backupRestoreStatus.value = "Failed to load sample data: ${e.message}"
            }
        }
    }

    private suspend fun insertSampleRecords() {
        val dao = database.appDao()
        val now = System.currentTimeMillis()
        fun daysAgo(days: Long, hoursOffset: Long = 0): Long {
            return now - TimeUnit.DAYS.toMillis(days) - TimeUnit.HOURS.toMillis(hoursOffset)
        }

        val emmaId = dao.insertClient(
            Client(
                name = "Emma Stone",
                phone = "+1 555-0142",
                email = "emma.stone@example.com",
                notes = "Design retainer account",
                createdAt = daysAgo(24)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = emmaId, date = daysAgo(2, 3), amount = 600.0, type = "GIVEN", notes = "Advance retainer deposit"))
        dao.insertOperation(Operation(clientId = emmaId, date = daysAgo(0, 4), amount = 250.0, type = "RECEIVED", notes = "Partial invoice settlement"))

        val thomasId = dao.insertClient(
            Client(
                name = "Thomas Wright",
                phone = "+1 555-0188",
                email = "t.wright@example.com",
                notes = "Equipment lease",
                createdAt = daysAgo(30)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = thomasId, date = daysAgo(4, 2), amount = 900.0, type = "RECEIVED", notes = "Equipment lease prepayment"))
        dao.insertOperation(Operation(clientId = thomasId, date = daysAgo(1, 5), amount = 300.0, type = "GIVEN", notes = "Maintenance reimbursement"))

        val sarahId = dao.insertClient(
            Client(
                name = "Sarah Connor",
                phone = "+1 555-0194",
                email = "sarah.c@example.com",
                notes = "Q2 consulting",
                createdAt = daysAgo(40)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = sarahId, date = daysAgo(6, 1), amount = 450.0, type = "GIVEN", notes = "Q2 consulting milestone"))
        dao.insertOperation(Operation(clientId = sarahId, date = daysAgo(5, 2), amount = 450.0, type = "RECEIVED", notes = "Wire transfer settled"))

        val davidId = dao.insertClient(
            Client(
                name = "David Brown",
                phone = "+1 555-0126",
                email = "david.b@example.com",
                notes = "Supplier stock account",
                createdAt = daysAgo(18)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = davidId, date = daysAgo(3, 6), amount = 1150.0, type = "GIVEN", notes = "Supplier stock deposit"))
        dao.insertOperation(Operation(clientId = davidId, date = daysAgo(1, 1), amount = 250.0, type = "RECEIVED", notes = "Damaged item credit"))

        val lindaId = dao.insertClient(
            Client(
                name = "Linda Davis",
                phone = "+1 555-0171",
                email = "linda.davis@example.com",
                notes = "Monthly store credit",
                createdAt = daysAgo(21)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = lindaId, date = daysAgo(7, 3), amount = 720.0, type = "RECEIVED", notes = "Monthly store credit"))
        dao.insertOperation(Operation(clientId = lindaId, date = daysAgo(3, 2), amount = 300.0, type = "GIVEN", notes = "Cash draw repayment"))

        val markId = dao.insertClient(
            Client(
                name = "Mark Lee",
                phone = "+1 555-0160",
                email = "mark.lee@example.com",
                notes = "Delivery partner",
                createdAt = daysAgo(15)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = markId, date = daysAgo(9, 4), amount = 200.0, type = "GIVEN", notes = "Delivery fee cover"))
        dao.insertOperation(Operation(clientId = markId, date = daysAgo(8, 2), amount = 200.0, type = "RECEIVED", notes = "Cash repayment received"))

        val amineId = dao.insertClient(
            Client(
                name = "Amine Benali",
                phone = "+1 555-0155",
                email = "amine.b@example.com",
                notes = "Wholesale orders",
                createdAt = daysAgo(12)
            )
        ).toInt()
        dao.insertOperation(Operation(clientId = amineId, date = daysAgo(5, 4), amount = 1500.0, type = "RECEIVED", notes = "Wholesale order advance"))
        dao.insertOperation(Operation(clientId = amineId, date = daysAgo(0, 1), amount = 370.0, type = "GIVEN", notes = "First shipment delivered"))
    }

    // --- Backup & Restore execution ---

    fun triggerBackup(): String? {
        return try {
            val clients = clientsMap.value.values.toList()
            val operations = allOperations.value
            val json = FinanceExportHelper.exportBackupJson(clients, operations)
            backupRestoreStatus.value = "Backup created successfully!"
            json
        } catch (e: Exception) {
            backupRestoreStatus.value = "Backup failed: ${e.message}"
            null
        }
    }

    fun triggerRestore(jsonString: String) {
        viewModelScope.launch {
            try {
                val (clients, operations) = FinanceExportHelper.importBackupJson(jsonString)
                database.appDao().clearAllClients()
                for (client in clients) {
                    database.appDao().insertClient(client)
                }
                for (op in operations) {
                    database.appDao().insertOperation(op)
                }
                backupRestoreStatus.value = "Backup restored successfully!"
            } catch (e: Exception) {
                backupRestoreStatus.value = "Restore failed: ${e.message}"
            }
        }
    }

    fun dismissBackupStatus() {
        backupRestoreStatus.value = null
    }
}
