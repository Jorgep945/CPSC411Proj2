package com.example.userdirectory.data.repository

import com.example.userdirectory.data.local.UserDao
import com.example.userdirectory.data.mapper.toDomain
import com.example.userdirectory.data.mapper.toEntity
import com.example.userdirectory.data.remote.UserApiService
import com.example.userdirectory.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(
    private val api: UserApiService,
    private val dao: UserDao
) {

    // Single source of truth: Room
    val allUsers: Flow<List<User>> =
        dao.getAllUsers()
            .map { list -> list.map { it.toDomain() } }

    fun searchUsers(query: String): Flow<List<User>> =
        if (query.isBlank()) {
            allUsers
        } else {
            dao.searchUsers(query)
                .map { list -> list.map { it.toDomain() } }
        }

    // Offline-first refresh: updates local DB, UI updates via Flow
    suspend fun refreshUsers() {
        val remoteUsers = api.getUsers()
        val entities = remoteUsers.map { it.toEntity() }
        dao.insertUsers(entities)
    }
}
