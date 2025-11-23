package com.mcpclient.examples.data.repository

import com.mcpclient.examples.data.datasource.local.ToolLocalDataSource
import com.mcpclient.examples.data.datasource.remote.ToolRemoteDataSource
import com.mcpclient.examples.data.mapper.ToolMapper
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementation of ToolRepository following Repository pattern.
 *
 * This class coordinates between remote and local data sources,
 * implementing caching strategy and data synchronization.
 *
 * @param remoteDataSource Remote data source for server communication
 * @param localDataSource Local data source for caching
 * @param mapper Mapper for converting between data and domain models
 */
class ToolRepositoryImpl(
    private val remoteDataSource: ToolRemoteDataSource,
    private val localDataSource: ToolLocalDataSource,
    private val mapper: ToolMapper
) : ToolRepository {

    /**
     * Get tools with cache-first strategy.
     * Try remote first, fallback to cache on failure.
     */
    override suspend fun getTools(): Result<List<Tool>> {
        return try {
            // Try to fetch from remote
            val remoteResult = remoteDataSource.fetchTools()

            remoteResult.fold(
                onSuccess = { toolEntities ->
                    // Cache the results
                    localDataSource.saveTools(toolEntities)
                    // Map to domain models
                    val tools = toolEntities.map { mapper.toDomain(it) }
                    Result.success(tools)
                },
                onFailure = { exception ->
                    // Fallback to cache
                    val cachedTools = localDataSource.getTools()
                    if (cachedTools.isNotEmpty()) {
                        Result.success(cachedTools.map { mapper.toDomain(it) })
                    } else {
                        Result.failure(exception)
                    }
                }
            )
        } catch (e: Exception) {
            // On any error, try cache
            val cachedTools = localDataSource.getTools()
            if (cachedTools.isNotEmpty()) {
                Result.success(cachedTools.map { mapper.toDomain(it) })
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getToolByName(name: String): Result<Tool?> {
        return try {
            // First check cache
            val cached = localDataSource.getToolByName(name)
            if (cached != null) {
                return Result.success(mapper.toDomain(cached))
            }

            // If not in cache, fetch all and find
            getTools().map { tools ->
                tools.find { it.name == name }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun executeTool(
        toolName: String,
        arguments: Map<String, Any>
    ): Result<ToolResult> {
        return try {
            val result = remoteDataSource.executeTool(toolName, arguments)

            result.map { entity ->
                // Save execution to history
                localDataSource.saveToolExecution(entity)
                mapper.toToolResult(entity)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observe tools as a Flow.
     * Emits cached tools and updates when cache changes.
     */
    override fun observeTools(): Flow<List<Tool>> {
        return localDataSource.observeTools().map { entities ->
            entities.map { mapper.toDomain(it) }
        }
    }

    override suspend fun getCachedTools(): List<Tool> {
        return localDataSource.getTools().map { mapper.toDomain(it) }
    }

    override suspend fun refreshTools(): Result<Unit> {
        return try {
            val result = remoteDataSource.fetchTools()
            result.fold(
                onSuccess = { tools ->
                    localDataSource.clearTools()
                    localDataSource.saveTools(tools)
                    Result.success(Unit)
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
