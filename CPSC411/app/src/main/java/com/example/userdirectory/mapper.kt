package com.example.userdirectory.data.mapper

import com.example.userdirectory.data.local.UserEntity
import com.example.userdirectory.data.remote.ApiUserDto
import com.example.userdirectory.domain.model.User

fun ApiUserDto.toEntity(): UserEntity =
    UserEntity(
        id = id,
        name = name,
        username = username,
        email = email,
        phone = phone,
        website = website
    )

fun UserEntity.toDomain(): User =
    User(
        id = id,
        name = name,
        email = email,
        phone = phone
    )
