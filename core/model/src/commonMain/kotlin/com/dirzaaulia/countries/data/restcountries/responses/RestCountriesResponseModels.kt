package com.dirzaaulia.countries.data.restcountries.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RestCountriesEnvelope(
    val data: RestCountriesData? = null,
    val errors: List<RestCountriesApiError> = emptyList(),
)

@Serializable
data class RestCountriesData(
    val objects: List<RestCountryResponse> = emptyList(),
    val meta: RestCountriesPageMeta? = null,
    @SerialName("_demo") val demo: RestCountriesDemoNotice? = null,
)

@Serializable
data class RestCountriesApiError(
    val message: String? = null,
    val code: String? = null,
)

@Serializable
data class RestCountriesDemoNotice(
    val message: String? = null,
)

@Serializable
data class RestCountriesPageMeta(
    val total: Int? = null,
    val count: Int? = null,
    val limit: Int? = null,
    val offset: Int? = null,
    val more: Boolean? = null,
)

@Serializable
data class RestCountryResponse(
    val names: RestCountryNames? = null,
    val codes: RestCountryCodes? = null,
    val flag: RestCountryFlag? = null,
    val capitals: List<RestCountryCapital> = emptyList(),
    val region: String? = null,
    val subregion: String? = null,
    val area: RestCountryArea? = null,
    val borders: List<String> = emptyList(),
    @SerialName("calling_codes") val callingCodes: List<String> = emptyList(),
    val currencies: List<RestCountryCurrencyResponse> = emptyList(),
    val languages: List<RestCountryLanguageResponse> = emptyList(),
    val leaders: List<RestCountryLeader> = emptyList(),
    val memberships: RestCountryMemberships? = null,
    val population: Long? = null,
    val timezones: List<String> = emptyList(),
    val tlds: List<String> = emptyList(),
    val cars: RestCountryCars? = null,
    val classification: RestCountryClassification? = null,
    val continents: List<String> = emptyList(),
    val coordinates: RestCountryCoordinates? = null,
    val date: RestCountryDate? = null,
    val demonyms: Map<String, RestCountryDemonym>? = null,
    val economy: RestCountryEconomy? = null,
    val governmentType: String? = null,
    val links: RestCountryLinks? = null,
    val landlocked: Boolean? = null,
    val numberFormat: RestCountryNumberFormat? = null,
    val parent: RestCountryParent? = null,
    val postalCode: RestCountryPostalCode? = null,
    val units: RestCountryUnits? = null,
    val uuid: String? = null,
)

@Serializable
data class RestCountryNames(
    val common: String? = null,
    val official: String? = null,
    val alternates: List<String> = emptyList(),
    val native: Map<String, RestCountryLocalizedName> = emptyMap(),
    val translations: Map<String, RestCountryLocalizedName> = emptyMap(),
)

@Serializable
data class RestCountryLocalizedName(
    val common: String? = null,
    val official: String? = null,
)

@Serializable
data class RestCountryCodes(
    @SerialName("alpha_2") val alpha2: String? = null,
    @SerialName("alpha_3") val alpha3: String? = null,
    val ccn3: String? = null,
    val fips: String? = null,
    val gec: String? = null,
    val cioc: String? = null,
    val fifa: String? = null,
)

@Serializable
data class RestCountryFlag(
    val emoji: String? = null,
    val unicode: String? = null,
    @SerialName("html_entity") val htmlEntity: String? = null,
    @SerialName("url_png") val pngUrl: String? = null,
    @SerialName("url_svg") val svgUrl: String? = null,
    val description: String? = null,
    val colors: RestCountryFlagColors? = null,
)

@Serializable
data class RestCountryFlagColors(
    val dominant: String? = null,
    val prominent: String? = null,
    val palette: List<RestCountryFlagColor> = emptyList(),
    val swatches: Map<String, String?> = emptyMap(),
)

@Serializable
data class RestCountryFlagColor(
    val hex: String? = null,
    val proportion: Double? = null,
)

@Serializable
data class RestCountryCapital(
    val name: String? = null,
    val coordinates: RestCountryCoordinates? = null,
    val attributes: RestCountryCapitalAttributes? = null,
)

@Serializable
data class RestCountryCapitalAttributes(
    val primary: Boolean? = null,
    val constitutional: Boolean? = null,
    val administrative: Boolean? = null,
    val executive: Boolean? = null,
    val legislative: Boolean? = null,
    val judicial: Boolean? = null,
)

@Serializable
data class RestCountryArea(
    val kilometers: Double? = null,
    val miles: Double? = null,
)

@Serializable
data class RestCountryCoordinates(
    val lat: Double? = null,
    val lng: Double? = null,
)

@Serializable
data class RestCountryCurrencyResponse(
    val code: String? = null,
    val name: String? = null,
    val symbol: String? = null,
)

@Serializable
data class RestCountryLanguageResponse(
    val iso639_1: String? = null,
    val iso639_2: String? = null,
    val iso639_3: String? = null,
    val bcp47: String? = null,
    val name: String? = null,
    val nativeName: String? = null,
)
