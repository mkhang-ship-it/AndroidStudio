package com.aistudy.aistudy.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aistudy.aistudy.data.db.AppDatabase
import com.aistudy.aistudy.data.repository.ProfileRepositoryImpl
import com.aistudy.aistudy.domain.model.entity.User
import com.aistudy.aistudy.domain.model.enums.EducationLevel
import com.aistudy.aistudy.domain.model.enums.ExplanationStyle
import com.aistudy.aistudy.domain.model.enums.Subject
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileOnboardingTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: ProfileRepositoryImpl
    private var userId: Long = 0L

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProfileRepositoryImpl(db.profileDao())
        userId = db.userDao().insert(
            User(
                email = "onboarding-test@example.com",
                passwordHash = "hash",
                passwordSalt = "salt",
                displayName = "Onboarding Test",
                createdAt = 0L
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun completeOnboarding_persistsSelectedSubjects() = runBlocking {
        val subjects = setOf(Subject.MATHEMATICS, Subject.PROGRAMMING)

        repository.completeOnboarding(
            userId = userId,
            level = EducationLevel.UNIVERSITY,
            subjects = subjects,
            style = ExplanationStyle.STEP_BY_STEP
        )

        val saved = db.profileDao().findByUser(userId)
        assertNotNull(saved)
        assertEquals(subjects, saved!!.subjectCodes)
        assertNotNull(saved.onboardedAt)
    }
}
