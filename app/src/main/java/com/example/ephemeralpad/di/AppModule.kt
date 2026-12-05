package com.example.ephemeralpad.di

import android.content.Context
import androidx.room.Room
import com.example.ephemeralpad.data.local.AppDatabase
import com.example.ephemeralpad.data.local.NoteDao
import com.example.ephemeralpad.data.repository.NoteRepositoryImpl
import com.example.ephemeralpad.domain.repository.NoteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ephemeral_pad.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideNoteDao(db: AppDatabase): NoteDao = db.noteDao()

    @Provides
    @Singleton
    fun provideNoteRepository(
        dao: NoteDao,
        @ApplicationContext context: Context
    ): NoteRepository = NoteRepositoryImpl(dao, context)
}
