package com.example.products_app.di

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.di_starterapplication.data.repository.ProductsRepository
import com.example.di_starterapplication.data.repository.ProductsRepositoryImpl
import com.example.products_app.all.AllProductsViewModel
import com.example.products_app.data.local.ProductsDataBase
import com.example.products_app.data.local.ProductsLocalDataSource
import com.example.products_app.data.remote.ProductsRemoteDataSourceImpl
import com.example.products_app.fav.FavProductsViewModel
import kotlinx.coroutines.channels.Channel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val dataModule = module {
    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    }

    single<ProductsDataBase> {
        Room.databaseBuilder(
            androidContext(),
            ProductsDataBase::class.java,
            "products_db"
        ).build()
    }

    single {
        val retrofit = get<Retrofit>()
        retrofit.create(ProductsRemoteDataSourceImpl::class.java)
    }

    single {
        val dataBase = get<ProductsDataBase>()
        dataBase.getProductsDao()
    }


    factory<ProductsRemoteDataSourceImpl> { ProductsRemoteDataSourceImpl(get()) }
    factory<ProductsLocalDataSource> { ProductsLocalDataSource(get()) }
    single<ProductsRepository>{ ProductsRepositoryImpl(get(), get()) }

    viewModel<AllProductsViewModel> { AllProductsViewModel(get()) }
}
