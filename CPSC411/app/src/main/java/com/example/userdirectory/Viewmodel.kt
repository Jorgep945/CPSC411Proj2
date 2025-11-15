package com.example.userdirectory

package com.example.userdirectory.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.userdirectory.data.repository.UserRepository
import com.example.userdirectory.domain.model.User
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class UserDirectoryViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val users: StateFlow<List<User>> =
        searchQuery
            .flatMapLatest { query -> repository.searchUsers(query) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                _errorMessage.value = null
                repository.refreshUsers()
            } catch (e: Exception) {
                // Offline / network error – keep showing cached Room data
                _errorMessage.value =
                    "Failed to refresh users. Showing cached data."
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
}

@Suppress("UNCHECKED_CAST")
class UserDirectoryViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserDirectoryViewModel::class.java)) {
            return UserDirectoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
