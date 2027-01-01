package io.trewartha.positional.location.ui.format

import java.text.DecimalFormatSymbols
import java.util.Locale

internal val Locale.coordinateSeparator: String
    get() = if (DecimalFormatSymbols.getInstance(this).decimalSeparator == ',') "; " else ", "
