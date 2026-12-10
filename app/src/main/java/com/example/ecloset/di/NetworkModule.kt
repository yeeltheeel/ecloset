package com.example.ecloset.di

import com.example.ecloset.BuildConfig
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.remote.api.AuthApi
import com.example.ecloset.user.remote.api.ClothesApi
import com.example.ecloset.user.remote.api.OutfitsApi
import com.example.ecloset.user.remote.api.UserApi
import com.example.ecloset.user.remote.api.WeatherApi
import com.example.ecloset.user.remote.datasource.AuthRemoteDataSource
import com.example.ecloset.user.remote.datasource.ClothesRemoteDataSource
import com.example.ecloset.user.remote.datasource.OutfitsRemoteDataSource
import com.example.ecloset.user.remote.datasource.UserRemoteDataSource
import com.example.ecloset.user.remote.datasource.WeatherRemoteDataSource
import com.example.ecloset.user.remote.interceptor.AuthInterceptor
import com.example.ecloset.user.remote.interceptor.TokenAuthenticator
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

	// ====================================================================
	// Gson
	// ====================================================================
	@Provides @Singleton
	fun provideGson(): Gson = GsonBuilder()
		.registerTypeAdapter(LocalDate::class.java, JsonDeserializer<LocalDate> { json, _, _ ->
			LocalDate.parse(json.asString)
		})
		.registerTypeAdapter(LocalDate::class.java, JsonSerializer<LocalDate> { src, _, _ ->
			JsonPrimitive(src.toString())
		})
		.create()

	// ====================================================================
	// Interceptors
	// ====================================================================
	@Provides @Singleton
	fun provideLoggingInterceptor(): HttpLoggingInterceptor =
		HttpLoggingInterceptor().apply {
			level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
		}

	@Provides @Singleton
	fun provideAuthInterceptor(sessionManager: SessionManager): AuthInterceptor =
		AuthInterceptor(sessionManager)

	// ====================================================================
	// OkHttpClients — MUST be @Named (two different OkHttpClient bindings)
	// ====================================================================
	@Provides @Singleton
	@Named("BaseClient")
	fun provideBaseOkHttpClient(
		loggingInterceptor: HttpLoggingInterceptor,
		authInterceptor: AuthInterceptor
	): OkHttpClient = OkHttpClient.Builder()
		.connectTimeout(15, TimeUnit.SECONDS)
		.readTimeout(15, TimeUnit.SECONDS)
		.writeTimeout(15, TimeUnit.SECONDS)
		.addInterceptor(loggingInterceptor)
		.addInterceptor(authInterceptor)
		.build()

	@Provides @Singleton
	@Named("MainClient")
	fun provideMainOkHttpClient(
		@Named("BaseClient") baseClient: OkHttpClient,
		sessionManager: SessionManager,
		authApi: Provider<AuthApi>            // Provider — breaks the cycle
	): OkHttpClient = baseClient.newBuilder()
		.authenticator(TokenAuthenticator(sessionManager, authApi))
		.build()

	// ====================================================================
	// Retrofit — MUST be @Named (two different Retrofit bindings)
	// ====================================================================
	@Provides @Singleton
	@Named("AuthRetrofit")
	fun provideAuthRetrofit(
		@Named("BaseClient") baseClient: OkHttpClient,
		gson: Gson
	): Retrofit = Retrofit.Builder()
		.baseUrl(BuildConfig.BASE_URL)
		.client(baseClient)
		.addConverterFactory(GsonConverterFactory.create(gson))
		.build()

	@Provides @Singleton
	@Named("MainRetrofit")
	fun provideMainRetrofit(
		@Named("MainClient") mainClient: OkHttpClient,
		gson: Gson
	): Retrofit = Retrofit.Builder()
		.baseUrl(BuildConfig.BASE_URL)
		.client(mainClient)
		.addConverterFactory(GsonConverterFactory.create(gson))
		.build()

	// ====================================================================
	// APIs — each consumes its properly-qualified Retrofit
	// ====================================================================
	@Provides @Singleton
	fun provideAuthApi(@Named("AuthRetrofit") retrofit: Retrofit): AuthApi =
		retrofit.create(AuthApi::class.java)

	@Provides @Singleton
	fun provideClothesApi(@Named("MainRetrofit") retrofit: Retrofit): ClothesApi =
		retrofit.create(ClothesApi::class.java)

	@Provides @Singleton
	fun provideOutfitsApi(@Named("MainRetrofit") retrofit: Retrofit): OutfitsApi =
		retrofit.create(OutfitsApi::class.java)

	@Provides @Singleton
	fun provideUserApi(@Named("MainRetrofit") retrofit: Retrofit): UserApi =
		retrofit.create(UserApi::class.java)

	@Provides @Singleton
	fun provideWeatherApi(@Named("MainRetrofit") retrofit: Retrofit): WeatherApi =
		retrofit.create(WeatherApi::class.java)

	// ====================================================================
	// Data sources
	// ====================================================================
	@Provides @Singleton
	fun provideAuthRemoteDS(
		api: AuthApi,
		sessionManager: SessionManager
	): AuthRemoteDataSource = AuthRemoteDataSource(api, sessionManager)

	@Provides @Singleton
	fun provideClothesRemoteDS(api: ClothesApi): ClothesRemoteDataSource =
		ClothesRemoteDataSource(api)

	@Provides @Singleton
	fun provideOutfitsRemoteDS(api: OutfitsApi, gson: Gson): OutfitsRemoteDataSource =
		OutfitsRemoteDataSource(api, gson)

	@Provides @Singleton
	fun provideUserRemoteDS(api: UserApi): UserRemoteDataSource =
		UserRemoteDataSource(api)

	@Provides @Singleton
	fun provideWeatherRemoteDS(api: WeatherApi, gson: Gson): WeatherRemoteDataSource =
		WeatherRemoteDataSource(api, gson)
}