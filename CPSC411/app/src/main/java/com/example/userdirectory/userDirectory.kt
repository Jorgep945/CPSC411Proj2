package com.example.userdirectory

import android.app.Application
import androidx.room.Room
import com.example.userdirectory.data.local.AppDatabase
import com.example.userdirectory.data.remote.UserApiService
import com.example.userdirectory.data.repository.UserRepository
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class UserDirectoryApplication : Application() {

    lateinit var userRepository: UserRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "users.db"
        ).build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        val api = retrofit.create(UserApiService::class.java)

        userRepository = UserRepository(
            api = api,
            dao = db.userDao()
        )
    }
}
