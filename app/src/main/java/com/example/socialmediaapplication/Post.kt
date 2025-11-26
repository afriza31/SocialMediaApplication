package com.example.socialmediaapplication

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "post")
data class Post(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo (name = "id")
    val id: Int = 0,

    @ColumnInfo (name = "username")
    val username: String,

    @ColumnInfo (name = "caption")
    val caption: String,

    val imageUri: String? = null,

    val imageRes: Int? = null
)
