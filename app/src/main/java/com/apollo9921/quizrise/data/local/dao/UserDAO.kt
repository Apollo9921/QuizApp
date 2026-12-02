package com.apollo9921.quizrise.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.apollo9921.quizrise.data.local.entity.UserEntity

@Dao
interface UserDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM user_table")
    fun fetchUser() : UserEntity

    @Query("UPDATE user_table SET totalPoints = totalPoints + :totalPoints, totalPointsPossible = totalPointsPossible + :totalPointsPossible WHERE name =:name")
    suspend fun updatePoints(totalPoints: Int, totalPointsPossible: Int, name: String)

    @Query("UPDATE user_table SET badge =:badge WHERE name =:name")
    fun updateBadge(badge: String, name: String)

    @Query("UPDATE user_table SET session =:session WHERE name =:name")
    fun updateSession(session: String, name: String)

    @Query("DELETE FROM user_table")
    suspend fun clearAllData()

    @Query("UPDATE user_table SET name=:name WHERE name =:oldName")
    suspend fun updateName(name: String, oldName: String)

    @Query("UPDATE user_table SET currentStreak=:currentStreak, currentLives=:currentLives, lastLoginDate=:lastLoginDate WHERE name =:name")
    suspend fun updateStreak(currentStreak: Int, currentLives: Int, lastLoginDate: Long, name: String)

    @Query("UPDATE user_table SET currentLives=:currentLives WHERE name =:name")
    suspend fun updateLives(currentLives: Int, name: String)
}