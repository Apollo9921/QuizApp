package com.apollo9921.quizrise.di

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.WorkManager
import com.apollo9921.quizrise.data.local.database.QuizDatabase
import com.apollo9921.quizrise.data.network.instance.Instance
import com.apollo9921.quizrise.data.repository.AuthRepositoryImpl
import com.apollo9921.quizrise.data.repository.CloudQuizTranslatorImpl
import com.apollo9921.quizrise.data.repository.GoogleAuthServiceImpl
import com.apollo9921.quizrise.data.repository.GoogleSignInLauncherHolder
import com.apollo9921.quizrise.data.repository.LeaderboardRepositoryImpl
import com.apollo9921.quizrise.data.repository.QuizRepositoryImpl
import com.apollo9921.quizrise.data.repository.RestoreAuthManagerImpl
import com.apollo9921.quizrise.data.repository.ResultsRepositoryImpl
import com.apollo9921.quizrise.data.repository.UserRepositoryImpl
import com.apollo9921.quizrise.domain.repository.AuthRepository
import com.apollo9921.quizrise.domain.repository.CloudQuizTranslator
import com.apollo9921.quizrise.domain.repository.GoogleAuthService
import com.apollo9921.quizrise.domain.repository.LeaderboardRepository
import com.apollo9921.quizrise.domain.repository.QuizRepository
import com.apollo9921.quizrise.domain.repository.RestoreAuthManager
import com.apollo9921.quizrise.domain.repository.ResultsRepository
import com.apollo9921.quizrise.domain.repository.UserRepository
import com.apollo9921.quizrise.domain.usecase.CalculateQuizResultUseCase
import com.apollo9921.quizrise.domain.usecase.ClearAllDataUseCase
import com.apollo9921.quizrise.domain.usecase.DeleteAccountUseCase
import com.apollo9921.quizrise.domain.usecase.FetchBadgeImageUseCase
import com.apollo9921.quizrise.domain.usecase.FetchBadgeUseCase
import com.apollo9921.quizrise.domain.usecase.FetchResultsUseCase
import com.apollo9921.quizrise.domain.usecase.FetchUserUseCase
import com.apollo9921.quizrise.domain.usecase.FormatProgressPercentageUseCase
import com.apollo9921.quizrise.domain.usecase.FormatQuizUseCase
import com.apollo9921.quizrise.domain.usecase.GetMyCategoryRankUseCase
import com.apollo9921.quizrise.domain.usecase.GetPlayerAheadByCategoryUseCase
import com.apollo9921.quizrise.domain.usecase.GetPlayerBehindByCategoryUseCase
import com.apollo9921.quizrise.domain.usecase.GetQuizUseCase
import com.apollo9921.quizrise.domain.usecase.GetTopPlayersByCategoryUseCase
import com.apollo9921.quizrise.domain.usecase.GetTopPlayersByLevelUseCase
import com.apollo9921.quizrise.domain.usecase.GetUserLevelRankUseCase
import com.apollo9921.quizrise.domain.usecase.InsertResultsUseCase
import com.apollo9921.quizrise.domain.usecase.InsertNewResultsUseCase
import com.apollo9921.quizrise.domain.usecase.InsertUserUseCase
import com.apollo9921.quizrise.domain.usecase.InsertNewUserUseCase
import com.apollo9921.quizrise.domain.usecase.PostSessionUseCase
import com.apollo9921.quizrise.domain.usecase.PostUserUseCase
import com.apollo9921.quizrise.domain.usecase.PostUserAndResultsUseCase
import com.apollo9921.quizrise.domain.usecase.PostUserAnonymouslyUseCase
import com.apollo9921.quizrise.domain.usecase.SaveQuizUseCase
import com.apollo9921.quizrise.domain.usecase.UpdateLivesUseCase
import com.apollo9921.quizrise.domain.usecase.UpdateNameUseCase
import com.apollo9921.quizrise.domain.usecase.UpdatePasswordByLinkUseCase
import com.apollo9921.quizrise.domain.usecase.UpdateStreakUseCase
import com.apollo9921.quizrise.domain.usecase.UpdateUserSessionUseCase
import com.apollo9921.quizrise.domain.util.NetworkObserver
import com.apollo9921.quizrise.presentation.screens.categories.CategoriesViewModel
import com.apollo9921.quizrise.presentation.screens.deleteAccount.DeleteAccountViewModel
import com.apollo9921.quizrise.presentation.screens.editUsername.EditUsernameViewModel
import com.apollo9921.quizrise.presentation.screens.forgotPassword.ForgotPasswordViewModel
import com.apollo9921.quizrise.presentation.screens.leaderboard.LeaderboardViewModel
import com.apollo9921.quizrise.presentation.screens.profile.ProfileViewModel
import com.apollo9921.quizrise.presentation.screens.progress.ProgressViewModel
import com.apollo9921.quizrise.presentation.screens.quiz.QuizViewModel
import com.apollo9921.quizrise.presentation.screens.quizResult.QuizResultViewModel
import com.apollo9921.quizrise.presentation.screens.login.LoginViewModel
import com.apollo9921.quizrise.presentation.screens.register.RegisterViewModel
import com.apollo9921.quizrise.presentation.screens.results.ResultsViewModel
import com.apollo9921.quizrise.presentation.screens.settings.SettingsScreenViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val dispatchersModule = module {
    single(named("ioDispatcher")) { Dispatchers.IO }
}

val localModule = module {
    single {
        val migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_table ADD COLUMN currentStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_table ADD COLUMN currentLives INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_table ADD COLUMN lastLoginDate INTEGER NOT NULL DEFAULT 0")
            }
        }
        Room.databaseBuilder(
            androidContext(),
            QuizDatabase::class.java,
            "quiz_database"
        ).addMigrations(migration1To2).build()
    }
    single { get<QuizDatabase>().userDao() }
    single { get<QuizDatabase>().resultsDao() }
}

val networkModule = module {
    single { Instance }
    single { HttpClient(Android) }
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseFunctions.getInstance() }
    single { WorkManager.getInstance(androidContext()) }
}

val repositoryModule = module {
    single<ResultsRepository> { ResultsRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get(), get()) }
    single<QuizRepository> { QuizRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<GoogleAuthService> { GoogleAuthServiceImpl(androidContext(), get()) }
    single<CloudQuizTranslator> { CloudQuizTranslatorImpl(get()) }
    single<LeaderboardRepository> { LeaderboardRepositoryImpl(get()) }
    single { GoogleSignInLauncherHolder() }
    single<RestoreAuthManager> { RestoreAuthManagerImpl(androidContext()) }
}

val viewModelModule = module {
    viewModel { QuizViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { ProgressViewModel(get(), get()) }
    viewModel { QuizResultViewModel(get(), get(), get(), get(), get(), get(), get(),get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { LoginViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { LeaderboardViewModel(get(), get(), get(), get()) }
    viewModel { ResultsViewModel(get(), get()) }
    viewModel { DeleteAccountViewModel(get()) }
    viewModel { EditUsernameViewModel(get(), get(), get()) }
    viewModel { SettingsScreenViewModel(get(), get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { CategoriesViewModel(get(), get()) }
}

val useCaseModule = module {
    factory { GetQuizUseCase(get(), get(), androidContext()) }
    factory { FormatQuizUseCase(get()) }
    factory { FetchUserUseCase(get()) }
    factory { FormatProgressPercentageUseCase() }
    factory { FetchBadgeImageUseCase() }
    factory { FetchBadgeUseCase() }
    factory { InsertNewResultsUseCase(get()) }
    factory { InsertNewUserUseCase(get()) }
    factory { PostUserAndResultsUseCase(get()) }
    factory { PostUserUseCase(get()) }
    factory { InsertResultsUseCase(get()) }
    factory { InsertUserUseCase(get()) }
    factory { GetTopPlayersByLevelUseCase(get()) }
    factory { GetTopPlayersByCategoryUseCase(get()) }
    factory { FetchResultsUseCase(get()) }
    factory { ClearAllDataUseCase(get(), get()) }
    factory { PostSessionUseCase(get()) }
    factory { DeleteAccountUseCase(get(), get()) }
    factory { UpdateUserSessionUseCase(get()) }
    factory { PostUserAnonymouslyUseCase(get(), get(), get()) }
    factory { UpdateNameUseCase(get(), get()) }
    factory { SaveQuizUseCase(androidContext(), get(), get(), get()) }
    factory { CalculateQuizResultUseCase(get()) }
    factory { UpdatePasswordByLinkUseCase(get()) }
    factory { GetPlayerAheadByCategoryUseCase(get(), get(), androidContext()) }
    factory { GetPlayerBehindByCategoryUseCase(get(), get(), androidContext()) }
    factory { GetUserLevelRankUseCase(get()) }
    factory { GetMyCategoryRankUseCase(get(), get()) }
    factory { NetworkObserver(androidContext()) }
    factory { UpdateStreakUseCase(get()) }
    factory { UpdateLivesUseCase(get()) }
}