package com.sakina.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.admin.AdminAuditRepositoryImpl
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.AuthRepositoryImpl
import com.sakina.app.data.auth.appLogger
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.mosque.MosqueRepositoryImpl
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.data.note.NoteRepositoryImpl
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.data.tasbeeh.TasbeehRepositoryImpl
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRepositoryImpl
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.data.verification.VerificationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@Suppress("unused")
abstract class FirebaseModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindMosqueRepository(impl: MosqueRepositoryImpl): MosqueRepository

    @Binds
    @Singleton
    abstract fun bindTasbeehRepository(impl: TasbeehRepositoryImpl): TasbeehRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindVerificationRepository(impl: VerificationRepositoryImpl): VerificationRepository

    @Binds
    @Singleton
    abstract fun bindAdminAuditRepository(impl: AdminAuditRepositoryImpl): AdminAuditRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

        @Provides
        @Singleton
        fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

        @Provides
        @Singleton
        fun provideAppLogger(): AppLogger = appLogger
    }
}
