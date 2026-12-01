package com.unam.hyrulecompendium.data.remote

import com.unam.hyrulecompendium.data.model.CategoryResponse
import com.unam.hyrulecompendium.data.model.EntryResponse
import com.unam.hyrulecompendium.data.model.RegionsResponse
import retrofit2.http.GET
import retrofit2.http.Path

// Endpoints de categorias y entradas del Compendio v3
interface CompendiumApiService {

    @GET("category/{category}")
    suspend fun getEntriesByCategory(
        @Path("category") category: String
    ): CategoryResponse

    @GET("entry/{entry}")
    suspend fun getEntryByIdOrName(
        @Path("entry") entry: String
    ): EntryResponse
}

// Endpoints de regiones y santuarios de Breath of the Wild
interface HyruleRegionsApiService {

    @GET("regions/all")
    suspend fun getAllRegions(): RegionsResponse
}

