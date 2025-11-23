package com.mcpclient.examples.data.datasource.local

import com.mcpclient.examples.data.entity.ToolEntity
import com.mcpclient.examples.data.entity.ToolExecutionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local data source for Tool operations.
 * Provides in-memory caching with Flow support.
 *
 * In a production app, this would use Room database or DataStore.
 */
class ToolLocalDataSource {

    // In-memory cache (replace with Room DAO in production)
    private val toolsCache = mutableListOf<ToolEntity>()
    private val executionHistory = mutableListOf<ToolExecutionEntity>()

    // Flow for observing changes
    private val _toolsFlow = MutableStateFlow<List<ToolEntity>>(emptyList())

    /**
     * Get all cached tools
     */
    fun getTools(): List<ToolEntity> {
        return toolsCache.toList()
    }

    /**
     * Get a specific tool by name
     */
    fun getToolByName(name: String): ToolEntity? {
        return toolsCache.find { it.name == name }
    }

    /**
     * Save tools to cache
     */
    fun saveTools(tools: List<ToolEntity>) {
        toolsCache.clear()
        toolsCache.addAll(tools)
        _toolsFlow.value = toolsCache.toList()
    }

    /**
     * Clear all cached tools
     */
    fun clearTools() {
        toolsCache.clear()
        _toolsFlow.value = emptyList()
    }

    /**
     * Observe tools as a Flow
     */
    fun observeTools(): Flow<List<ToolEntity>> {
        return _toolsFlow.asStateFlow()
    }

    /**
     * Save a tool execution to history
     */
    fun saveToolExecution(execution: ToolExecutionEntity) {
        executionHistory.add(0, execution) // Add to beginning

        // Keep only last 100 executions
        if (executionHistory.size > 100) {
            executionHistory.removeAt(executionHistory.lastIndex)
        }
    }

    /**
     * Get execution history
     */
    fun getExecutionHistory(): List<ToolExecutionEntity> {
        return executionHistory.toList()
    }

    /**
     * Clear execution history
     */
    fun clearExecutionHistory() {
        executionHistory.clear()
    }
}


// ============================================================================
// ROOM DATABASE EXAMPLE (Production Implementation)
// ============================================================================

/*
// --- ToolDao.kt ---
@Dao
interface ToolDao {
    @Query("SELECT * FROM tools")
    fun observeTools(): Flow<List<ToolEntity>>

    @Query("SELECT * FROM tools")
    suspend fun getTools(): List<ToolEntity>

    @Query("SELECT * FROM tools WHERE name = :name")
    suspend fun getToolByName(name: String): ToolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTools(tools: List<ToolEntity>)

    @Query("DELETE FROM tools")
    suspend fun deleteAllTools()
}

// --- AppDatabase.kt ---
@Database(entities = [ToolEntity::class, ToolExecutionEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun toolDao(): ToolDao
}

// --- Converters.kt ---
class Converters {
    @TypeConverter
    fun fromMap(value: Map<String, Any>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toMap(value: String): Map<String, Any>? {
        return Gson().fromJson(value, object : TypeToken<Map<String, Any>>() {}.type)
    }
}
*/
