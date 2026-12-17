package com.beicode.skyweb.data

data class Country(val name: String, val code: String)

val SupportedCountries = listOf(
    Country("Kenya", "KE"),
    Country("Nigeria", "NG"),
    Country("South Africa", "ZA"),
    Country("United States", "US"),
    Country("United Kingdom", "GB"),
)
