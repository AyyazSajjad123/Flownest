package com.flownest.app.di

import android.content.Context
import androidx.room.Room
import com.flownest.app.data.db.AppDatabase
import com.flownest.app.data.db.CheckinDao
import com.flownest.app.data.db.FlowDao
import com.flownest.app.data.db.StepDao
import com.flownest.app.domain.repository.CheckinRepository
import com.flownest.app.domain.repository.FlowRepository
import com.flownest.app.domain.repository.TodayRepository
import com.flownest.app.data.repo.CheckinRepositoryImpl
import com.flownest.app.data.repo.FlowRepositoryImpl
import com.flownest.app.data.repo.TodayRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun db(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "flownest.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun flowDao(db: AppDatabase): FlowDao = db.flowDao()
    @Provides fun stepDao(db: AppDatabase): StepDao = db.stepDao()
    @Provides fun checkinDao(db: AppDatabase): CheckinDao = db.checkinDao()

    @Provides @Singleton
    fun flowRepo(flowDao: FlowDao, stepDao: StepDao): FlowRepository =
        FlowRepositoryImpl(flowDao, stepDao)

    @Provides @Singleton
    fun checkinRepo(checkinDao: CheckinDao): CheckinRepository =
        CheckinRepositoryImpl(checkinDao)

    @Provides @Singleton
    fun todayRepo(flowDao: FlowDao): TodayRepository =
        TodayRepositoryImpl(flowDao)
}
