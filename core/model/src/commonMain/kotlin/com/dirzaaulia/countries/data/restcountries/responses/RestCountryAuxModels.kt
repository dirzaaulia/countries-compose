package com.dirzaaulia.countries.data.restcountries.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RestCountryLeader(
    val assets: List<RestCountryLeaderAsset> = emptyList(),
    val attributes: RestCountryLeaderAttributes? = null,
    val links: RestCountryLeaderLinks? = null,
    val name: String? = null,
    val title: String? = null,
)

@Serializable
data class RestCountryLeaderAsset(
    val type: String? = null,
    val url: String? = null,
)

@Serializable
data class RestCountryLeaderAttributes(
    @SerialName("head_of_government") val headOfGovernment: Boolean? = null,
    @SerialName("head_of_state") val headOfState: Boolean? = null,
)

@Serializable
data class RestCountryLeaderLinks(
    val wikipedia: String? = null,
)

@Serializable
data class RestCountryMemberships(
    val un: Boolean? = null,
    val eu: Boolean? = null,
    val eurozone: Boolean? = null,
    val schengen: Boolean? = null,
    val nato: Boolean? = null,
    val commonwealth: Boolean? = null,
    val oecd: Boolean? = null,
    val g7: Boolean? = null,
    val g20: Boolean? = null,
    val brics: Boolean? = null,
    val opec: Boolean? = null,
    @SerialName("african_union") val africanUnion: Boolean? = null,
    val asean: Boolean? = null,
    @SerialName("arab_league") val arabLeague: Boolean? = null,
)

@Serializable
data class RestCountryCars(
    @SerialName("driving_side") val drivingSide: String? = null,
    val signs: List<String> = emptyList(),
)

@Serializable
data class RestCountryClassification(
    val sovereign: Boolean? = null,
    @SerialName("un_member") val unMember: Boolean? = null,
    @SerialName("un_observer") val unObserver: Boolean? = null,
    val disputed: Boolean? = null,
    val dependency: Boolean? = null,
    @SerialName("dependency_type") val dependencyType: String? = null,
    @SerialName("iso_status") val isoStatus: String? = null,
)

@Serializable
data class RestCountryDate(
    @SerialName("start_of_week") val startOfWeek: String? = null,
    @SerialName("academic_year_start") val academicYearStart: RestCountryDateParts? = null,
    @SerialName("fiscal_year_start") val fiscalYearStart: RestCountryFiscalYearStart? = null,
)

@Serializable
data class RestCountryDateParts(
    val month: Int? = null,
    val day: Int? = null,
)

@Serializable
data class RestCountryFiscalYearStart(
    val government: RestCountryDateParts? = null,
    val corporate: RestCountryCorporateYearStart? = null,
    val personal: RestCountryDateParts? = null,
)

@Serializable
data class RestCountryCorporateYearStart(
    val month: Int? = null,
    val day: Int? = null,
    val basis: String? = null,
)

@Serializable
data class RestCountryDemonym(
    val m: String? = null,
    val f: String? = null,
)

@Serializable
data class RestCountryEconomy(
    @SerialName("gini_coefficient") val giniCoefficient: Map<String, Double> = emptyMap(),
)

@Serializable
data class RestCountryLinks(
    val official: String? = null,
    val wikipedia: String? = null,
    @SerialName("open_street_maps") val openStreetMaps: String? = null,
    @SerialName("google_maps") val googleMaps: String? = null,
)

@Serializable
data class RestCountryNumberFormat(
    @SerialName("decimal_separator") val decimalSeparator: String? = null,
    @SerialName("thousands_separator") val thousandsSeparator: String? = null,
)

@Serializable
data class RestCountryParent(
    @SerialName("alpha_2") val alpha2: String? = null,
    @SerialName("alpha_3") val alpha3: String? = null,
)

@Serializable
data class RestCountryPostalCode(
    val format: String? = null,
    val regex: String? = null,
)

@Serializable
data class RestCountryUnits(
    @SerialName("measurement_system") val measurementSystem: String? = null,
    @SerialName("temperature_scale") val temperatureScale: String? = null,
)
