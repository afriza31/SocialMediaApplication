package com.example.socialmediaapplication

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PostDao {
    @Insert fun insert(post: Post)
    @Update fun update(post: Post)
    @Delete fun delete(post: Post)

    @Query("SELECT * FROM post ORDER BY id DESC")
    fun getAll(): LiveData<List<Post>>

    @Query("SELECT COUNT(*) FROM post")
    fun getCount(): Int

    @Query("DELETE FROM post")
    fun deleteAll()

    @Query("DELETE FROM sqlite_sequence WHERE name='post'")
    fun resetSequence()
}
