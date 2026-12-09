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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
	// gson
	@Provides @Singleton
	fun provideGson(): Gson = GsonBuilder()
		.registerTypeAdapter(LocalDate::class.java, JsonDeserializer<LocalDate> { json, _, _ ->
			LocalDate.parse(json.asString)
		})
		.registerTypeAdapter(LocalDate::class.java, JsonSerializer<LocalDate> { src, _, _ ->
			JsonPrimitive(src.toString())
		})
		.create()

	// LoggingInterceptor
	@Provides @Singleton
	fun provideLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
		level = if (BuildConfig.DEBUG)
			HttpLoggingInterceptor.Level.BODY
		else
			HttpLoggingInterceptor.Level.NONE
	}

	// AuthInterceptor
	@Provides @Singleton
	fun provideAuthInterceptor(sessionManager: SessionManager): AuthInterceptor = AuthInterceptor(sessionManager)

	// base OkHttpClient
	@Provides @Singleton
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

	// AuthRetrofit
	@Provides @Singleton
	fun provideAuthRetrofit(baseClient: OkHttpClient, gson: Gson): Retrofit =
		Retrofit.Builder()
			.baseUrl(BuildConfig.BASE_URL)
			.client(baseClient)
			.addConverterFactory(GsonConverterFactory.create(gson))
			.build()

	// AuthApi
	@Provides @Singleton
	fun provideAuthApi(authRetrofit: Retrofit): AuthApi = authRetrofit.create(AuthApi::class.java)

	// main OkHttpClient
	@Provides @Singleton
	fun provideMainOkHttpClient(
		baseClient: OkHttpClient,
		sessionManager: SessionManager,
		authApi: AuthApi
	): OkHttpClient = baseClient.newBuilder()
		.authenticator(TokenAuthenticator(sessionManager, authApi))
		.build()

	// retrofit
	@Provides @Singleton
	fun provideMainRetrofit(mainClient: OkHttpClient, gson: Gson): Retrofit =
		Retrofit.Builder()
			.baseUrl(BuildConfig.BASE_URL)
			.client(mainClient)
			.addConverterFactory(GsonConverterFactory.create(gson))
			.build()

	// api
	@Provides @Singleton
	fun provideClothesApi(retrofit: Retrofit): ClothesApi = retrofit.create(ClothesApi::class.java)

	@Provides @Singleton
	fun provideOutfitsApi(retrofit: Retrofit): OutfitsApi = retrofit.create(OutfitsApi::class.java)

	@Provides @Singleton
	fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

	@Provides @Singleton
	fun provideWeatherApi(retrofit: Retrofit): WeatherApi = retrofit.create(WeatherApi::class.java)

	// remote data sources
	@Provides @Singleton
	fun provideClothesRemoteDS(api: ClothesApi) = ClothesRemoteDataSource(api)

	@Provides @Singleton
	fun provideOutfitsRemoteDS(api: OutfitsApi, gson: Gson) = OutfitsRemoteDataSource(api, gson)

	@Provides @Singleton
	fun provideUserRemoteDS(api: UserApi) = UserRemoteDataSource(api)

	@Provides @Singleton
	fun provideAuthRemoteDS(api: AuthApi, sessionManager: SessionManager) = AuthRemoteDataSource(api, sessionManager)

	@Provides @Singleton
	fun provideWeatherRemoteDS(api: WeatherApi, gson: Gson) = WeatherRemoteDataSource(api, gson)
}
