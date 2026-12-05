package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import java.util.Locale

data class CountryDialCode(
    val isoCode: String,
    val name: String,
    val dialCode: String,
) {
    val flagEmoji: String
        get() = isoCodeToFlagEmoji(isoCode)
}

fun isoCodeToFlagEmoji(isoCode: String): String {
    val code = isoCode.trim().uppercase(Locale.US)
    if (code.length != 2 || !code[0].isLetter() || !code[1].isLetter()) return "\uD83C\uDFF3\uFE0F"
    val first = Character.codePointAt(code, 0) - 0x41 + 0x1F1E6
    val second = Character.codePointAt(code, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}

data class PhoneValidationRule(
    val minDigits: Int,
    val maxDigits: Int,
    val example: String,
    val requiredPrefix: String? = null,
)

fun phoneRuleForCountry(country: CountryDialCode): PhoneValidationRule {
    return when (country.isoCode.uppercase(Locale.US)) {
        "IN" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "98765 43210")
        "US", "CA" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "555 123 4567")
        "GB" -> PhoneValidationRule(minDigits = 10, maxDigits = 11, example = "7911 123456")
        "AE" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "50 123 4567")
        "SA" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "50 123 4567")
        "QA" -> PhoneValidationRule(minDigits = 8, maxDigits = 8, example = "3312 3456")
        "KW" -> PhoneValidationRule(minDigits = 8, maxDigits = 8, example = "9123 4567")
        "OM" -> PhoneValidationRule(minDigits = 8, maxDigits = 8, example = "9123 4567")
        "BH" -> PhoneValidationRule(minDigits = 8, maxDigits = 8, example = "3612 3456")
        "PK" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "300 1234567")
        "BD" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "1712 345678")
        "AU" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "412 345 678")
        "DE" -> PhoneValidationRule(minDigits = 10, maxDigits = 11, example = "151 12345678")
        "FR" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "6 12 34 56 78")
        "IT" -> PhoneValidationRule(minDigits = 9, maxDigits = 10, example = "312 345 6789")
        "ES" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "612 345 678")
        "NL" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "6 12345678")
        "SG" -> PhoneValidationRule(minDigits = 8, maxDigits = 8, example = "8123 4567")
        "MY" -> PhoneValidationRule(minDigits = 9, maxDigits = 10, example = "12 345 6789")
        "ID" -> PhoneValidationRule(minDigits = 9, maxDigits = 12, example = "812 3456 7890")
        "PH" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "917 123 4567")
        "ZA" -> PhoneValidationRule(minDigits = 9, maxDigits = 9, example = "71 234 5678")
        "NG" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "803 123 4567")
        "EG" -> PhoneValidationRule(minDigits = 10, maxDigits = 10, example = "10 1234 5678")
        "BR" -> PhoneValidationRule(minDigits = 10, maxDigits = 11, example = "11 91234 5678")
        "NZ" -> PhoneValidationRule(minDigits = 8, maxDigits = 10, example = "21 123 4567")
        else -> PhoneValidationRule(minDigits = 6, maxDigits = 15, example = "12345678")
    }
}

fun validatePhoneForCountry(country: CountryDialCode, localNumber: String, required: Boolean = true): String? {
    val digits = localNumber.filter { it.isDigit() }
    if (digits.isBlank()) {
        return if (required) "Phone number is required." else null
    }
    val rule = phoneRuleForCountry(country)
    if (digits.length < rule.minDigits) {
        return "${country.name} phone number must have at least ${rule.minDigits} digits (e.g. ${rule.example})."
    }
    if (digits.length > rule.maxDigits) {
        return "${country.name} phone number cannot exceed ${rule.maxDigits} digits."
    }
    return null
}

fun parsePhoneWithCountry(fullPhone: String): Pair<CountryDialCode, String> {
    val clean = fullPhone.trim()
    if (clean.isBlank()) return defaultCountryDialCode() to ""
    val withoutPlus = if (clean.startsWith("+")) clean.substring(1).trim() else clean
    val matched = WORLD_COUNTRIES
        .filter { withoutPlus.startsWith(it.dialCode.removePrefix("+")) }
        .maxByOrNull { it.dialCode.length }
    return if (matched != null) {
        val local = withoutPlus.removePrefix(matched.dialCode.removePrefix("+")).trim()
        matched to local
    } else {
        defaultCountryDialCode() to clean
    }
}

fun defaultCountryDialCode(): CountryDialCode {
    val localeCountry = Locale.getDefault().country.uppercase(Locale.US)
    return WORLD_COUNTRIES.firstOrNull { it.isoCode == localeCountry }
        ?: WORLD_COUNTRIES.first { it.isoCode == "IN" }
}

fun formatFullPhoneNumber(country: CountryDialCode, localNumber: String): String {
    val digits = localNumber.trim().filter { it.isDigit() || it == '+' }
    if (digits.isBlank()) return ""
    return if (digits.startsWith("+")) digits else "${country.dialCode} $digits"
}

val WORLD_COUNTRIES: List<CountryDialCode> = listOf(
    CountryDialCode("AF", "Afghanistan", "+93"),
    CountryDialCode("AL", "Albania", "+355"),
    CountryDialCode("DZ", "Algeria", "+213"),
    CountryDialCode("AS", "American Samoa", "+1684"),
    CountryDialCode("AD", "Andorra", "+376"),
    CountryDialCode("AO", "Angola", "+244"),
    CountryDialCode("AI", "Anguilla", "+1264"),
    CountryDialCode("AQ", "Antarctica", "+672"),
    CountryDialCode("AG", "Antigua and Barbuda", "+1268"),
    CountryDialCode("AR", "Argentina", "+54"),
    CountryDialCode("AM", "Armenia", "+374"),
    CountryDialCode("AW", "Aruba", "+297"),
    CountryDialCode("AU", "Australia", "+61"),
    CountryDialCode("AT", "Austria", "+43"),
    CountryDialCode("AZ", "Azerbaijan", "+994"),
    CountryDialCode("BS", "Bahamas", "+1242"),
    CountryDialCode("BH", "Bahrain", "+973"),
    CountryDialCode("BD", "Bangladesh", "+880"),
    CountryDialCode("BB", "Barbados", "+1246"),
    CountryDialCode("BY", "Belarus", "+375"),
    CountryDialCode("BE", "Belgium", "+32"),
    CountryDialCode("BZ", "Belize", "+501"),
    CountryDialCode("BJ", "Benin", "+229"),
    CountryDialCode("BM", "Bermuda", "+1441"),
    CountryDialCode("BT", "Bhutan", "+975"),
    CountryDialCode("BO", "Bolivia", "+591"),
    CountryDialCode("BA", "Bosnia and Herzegovina", "+387"),
    CountryDialCode("BW", "Botswana", "+267"),
    CountryDialCode("BR", "Brazil", "+55"),
    CountryDialCode("IO", "British Indian Ocean Territory", "+246"),
    CountryDialCode("VG", "British Virgin Islands", "+1284"),
    CountryDialCode("BN", "Brunei Darussalam", "+673"),
    CountryDialCode("BG", "Bulgaria", "+359"),
    CountryDialCode("BF", "Burkina Faso", "+226"),
    CountryDialCode("BI", "Burundi", "+257"),
    CountryDialCode("KH", "Cambodia", "+855"),
    CountryDialCode("CM", "Cameroon", "+237"),
    CountryDialCode("CA", "Canada", "+1"),
    CountryDialCode("CV", "Cape Verde", "+238"),
    CountryDialCode("KY", "Cayman Islands", "+1345"),
    CountryDialCode("CF", "Central African Republic", "+236"),
    CountryDialCode("TD", "Chad", "+235"),
    CountryDialCode("CL", "Chile", "+56"),
    CountryDialCode("CN", "China", "+86"),
    CountryDialCode("CX", "Christmas Island", "+61"),
    CountryDialCode("CC", "Cocos Islands", "+61"),
    CountryDialCode("CO", "Colombia", "+57"),
    CountryDialCode("KM", "Comoros", "+269"),
    CountryDialCode("CG", "Congo", "+242"),
    CountryDialCode("CD", "Congo (DRC)", "+243"),
    CountryDialCode("CK", "Cook Islands", "+682"),
    CountryDialCode("CR", "Costa Rica", "+506"),
    CountryDialCode("CI", "Cote d'Ivoire", "+225"),
    CountryDialCode("HR", "Croatia", "+385"),
    CountryDialCode("CU", "Cuba", "+53"),
    CountryDialCode("CW", "Curacao", "+599"),
    CountryDialCode("CY", "Cyprus", "+357"),
    CountryDialCode("CZ", "Czech Republic", "+420"),
    CountryDialCode("DK", "Denmark", "+45"),
    CountryDialCode("DJ", "Djibouti", "+253"),
    CountryDialCode("DM", "Dominica", "+1767"),
    CountryDialCode("DO", "Dominican Republic", "+1809"),
    CountryDialCode("EC", "Ecuador", "+593"),
    CountryDialCode("EG", "Egypt", "+20"),
    CountryDialCode("SV", "El Salvador", "+503"),
    CountryDialCode("GQ", "Equatorial Guinea", "+240"),
    CountryDialCode("ER", "Eritrea", "+291"),
    CountryDialCode("EE", "Estonia", "+372"),
    CountryDialCode("SZ", "Eswatini", "+268"),
    CountryDialCode("ET", "Ethiopia", "+251"),
    CountryDialCode("FK", "Falkland Islands", "+500"),
    CountryDialCode("FO", "Faroe Islands", "+298"),
    CountryDialCode("FJ", "Fiji", "+679"),
    CountryDialCode("FI", "Finland", "+358"),
    CountryDialCode("FR", "France", "+33"),
    CountryDialCode("GF", "French Guiana", "+594"),
    CountryDialCode("PF", "French Polynesia", "+689"),
    CountryDialCode("GA", "Gabon", "+241"),
    CountryDialCode("GM", "Gambia", "+220"),
    CountryDialCode("GE", "Georgia", "+995"),
    CountryDialCode("DE", "Germany", "+49"),
    CountryDialCode("GH", "Ghana", "+233"),
    CountryDialCode("GI", "Gibraltar", "+350"),
    CountryDialCode("GR", "Greece", "+30"),
    CountryDialCode("GL", "Greenland", "+299"),
    CountryDialCode("GD", "Grenada", "+1473"),
    CountryDialCode("GP", "Guadeloupe", "+590"),
    CountryDialCode("GU", "Guam", "+1671"),
    CountryDialCode("GT", "Guatemala", "+502"),
    CountryDialCode("GG", "Guernsey", "+44"),
    CountryDialCode("GN", "Guinea", "+224"),
    CountryDialCode("GW", "Guinea-Bissau", "+245"),
    CountryDialCode("GY", "Guyana", "+592"),
    CountryDialCode("HT", "Haiti", "+509"),
    CountryDialCode("HN", "Honduras", "+504"),
    CountryDialCode("HK", "Hong Kong", "+852"),
    CountryDialCode("HU", "Hungary", "+36"),
    CountryDialCode("IS", "Iceland", "+354"),
    CountryDialCode("IN", "India", "+91"),
    CountryDialCode("ID", "Indonesia", "+62"),
    CountryDialCode("IR", "Iran", "+98"),
    CountryDialCode("IQ", "Iraq", "+964"),
    CountryDialCode("IE", "Ireland", "+353"),
    CountryDialCode("IM", "Isle of Man", "+44"),
    CountryDialCode("IL", "Israel", "+972"),
    CountryDialCode("IT", "Italy", "+39"),
    CountryDialCode("JM", "Jamaica", "+1876"),
    CountryDialCode("JP", "Japan", "+81"),
    CountryDialCode("JE", "Jersey", "+44"),
    CountryDialCode("JO", "Jordan", "+962"),
    CountryDialCode("KZ", "Kazakhstan", "+7"),
    CountryDialCode("KE", "Kenya", "+254"),
    CountryDialCode("KI", "Kiribati", "+686"),
    CountryDialCode("KP", "Korea (North)", "+850"),
    CountryDialCode("KR", "Korea (South)", "+82"),
    CountryDialCode("KW", "Kuwait", "+965"),
    CountryDialCode("KG", "Kyrgyzstan", "+996"),
    CountryDialCode("LA", "Laos", "+856"),
    CountryDialCode("LV", "Latvia", "+371"),
    CountryDialCode("LB", "Lebanon", "+961"),
    CountryDialCode("LS", "Lesotho", "+266"),
    CountryDialCode("LR", "Liberia", "+231"),
    CountryDialCode("LY", "Libya", "+218"),
    CountryDialCode("LI", "Liechtenstein", "+423"),
    CountryDialCode("LT", "Lithuania", "+370"),
    CountryDialCode("LU", "Luxembourg", "+352"),
    CountryDialCode("MO", "Macau", "+853"),
    CountryDialCode("MG", "Madagascar", "+261"),
    CountryDialCode("MW", "Malawi", "+265"),
    CountryDialCode("MY", "Malaysia", "+60"),
    CountryDialCode("MV", "Maldives", "+960"),
    CountryDialCode("ML", "Mali", "+223"),
    CountryDialCode("MT", "Malta", "+356"),
    CountryDialCode("MH", "Marshall Islands", "+692"),
    CountryDialCode("MQ", "Martinique", "+596"),
    CountryDialCode("MR", "Mauritania", "+222"),
    CountryDialCode("MU", "Mauritius", "+230"),
    CountryDialCode("YT", "Mayotte", "+262"),
    CountryDialCode("MX", "Mexico", "+52"),
    CountryDialCode("FM", "Micronesia", "+691"),
    CountryDialCode("MD", "Moldova", "+373"),
    CountryDialCode("MC", "Monaco", "+377"),
    CountryDialCode("MN", "Mongolia", "+976"),
    CountryDialCode("ME", "Montenegro", "+382"),
    CountryDialCode("MS", "Montserrat", "+1664"),
    CountryDialCode("MA", "Morocco", "+212"),
    CountryDialCode("MZ", "Mozambique", "+258"),
    CountryDialCode("MM", "Myanmar", "+95"),
    CountryDialCode("NA", "Namibia", "+264"),
    CountryDialCode("NR", "Nauru", "+674"),
    CountryDialCode("NP", "Nepal", "+977"),
    CountryDialCode("NL", "Netherlands", "+31"),
    CountryDialCode("NC", "New Caledonia", "+687"),
    CountryDialCode("NZ", "New Zealand", "+64"),
    CountryDialCode("NI", "Nicaragua", "+505"),
    CountryDialCode("NE", "Niger", "+227"),
    CountryDialCode("NG", "Nigeria", "+234"),
    CountryDialCode("NU", "Niue", "+683"),
    CountryDialCode("NF", "Norfolk Island", "+672"),
    CountryDialCode("MK", "North Macedonia", "+389"),
    CountryDialCode("MP", "Northern Mariana Islands", "+1670"),
    CountryDialCode("NO", "Norway", "+47"),
    CountryDialCode("OM", "Oman", "+968"),
    CountryDialCode("PK", "Pakistan", "+92"),
    CountryDialCode("PW", "Palau", "+680"),
    CountryDialCode("PS", "Palestine", "+970"),
    CountryDialCode("PA", "Panama", "+507"),
    CountryDialCode("PG", "Papua New Guinea", "+675"),
    CountryDialCode("PY", "Paraguay", "+595"),
    CountryDialCode("PE", "Peru", "+51"),
    CountryDialCode("PH", "Philippines", "+63"),
    CountryDialCode("PL", "Poland", "+48"),
    CountryDialCode("PT", "Portugal", "+351"),
    CountryDialCode("PR", "Puerto Rico", "+1787"),
    CountryDialCode("QA", "Qatar", "+974"),
    CountryDialCode("RE", "Reunion", "+262"),
    CountryDialCode("RO", "Romania", "+40"),
    CountryDialCode("RU", "Russia", "+7"),
    CountryDialCode("RW", "Rwanda", "+250"),
    CountryDialCode("BL", "Saint Barthelemy", "+590"),
    CountryDialCode("SH", "Saint Helena", "+290"),
    CountryDialCode("KN", "Saint Kitts and Nevis", "+1869"),
    CountryDialCode("LC", "Saint Lucia", "+1758"),
    CountryDialCode("MF", "Saint Martin", "+590"),
    CountryDialCode("PM", "Saint Pierre and Miquelon", "+508"),
    CountryDialCode("VC", "Saint Vincent and the Grenadines", "+1784"),
    CountryDialCode("WS", "Samoa", "+685"),
    CountryDialCode("SM", "San Marino", "+378"),
    CountryDialCode("ST", "Sao Tome and Principe", "+239"),
    CountryDialCode("SA", "Saudi Arabia", "+966"),
    CountryDialCode("SN", "Senegal", "+221"),
    CountryDialCode("RS", "Serbia", "+381"),
    CountryDialCode("SC", "Seychelles", "+248"),
    CountryDialCode("SL", "Sierra Leone", "+232"),
    CountryDialCode("SG", "Singapore", "+65"),
    CountryDialCode("SX", "Sint Maarten", "+1721"),
    CountryDialCode("SK", "Slovakia", "+421"),
    CountryDialCode("SI", "Slovenia", "+386"),
    CountryDialCode("SB", "Solomon Islands", "+677"),
    CountryDialCode("SO", "Somalia", "+252"),
    CountryDialCode("ZA", "South Africa", "+27"),
    CountryDialCode("SS", "South Sudan", "+211"),
    CountryDialCode("ES", "Spain", "+34"),
    CountryDialCode("LK", "Sri Lanka", "+94"),
    CountryDialCode("SD", "Sudan", "+249"),
    CountryDialCode("SR", "Suriname", "+597"),
    CountryDialCode("SE", "Sweden", "+46"),
    CountryDialCode("CH", "Switzerland", "+41"),
    CountryDialCode("SY", "Syria", "+963"),
    CountryDialCode("TW", "Taiwan", "+886"),
    CountryDialCode("TJ", "Tajikistan", "+992"),
    CountryDialCode("TZ", "Tanzania", "+255"),
    CountryDialCode("TH", "Thailand", "+66"),
    CountryDialCode("TL", "Timor-Leste", "+670"),
    CountryDialCode("TG", "Togo", "+228"),
    CountryDialCode("TK", "Tokelau", "+690"),
    CountryDialCode("TO", "Tonga", "+676"),
    CountryDialCode("TT", "Trinidad and Tobago", "+1868"),
    CountryDialCode("TN", "Tunisia", "+216"),
    CountryDialCode("TR", "Turkey", "+90"),
    CountryDialCode("TM", "Turkmenistan", "+993"),
    CountryDialCode("TC", "Turks and Caicos Islands", "+1649"),
    CountryDialCode("TV", "Tuvalu", "+688"),
    CountryDialCode("UG", "Uganda", "+256"),
    CountryDialCode("UA", "Ukraine", "+380"),
    CountryDialCode("AE", "United Arab Emirates", "+971"),
    CountryDialCode("GB", "United Kingdom", "+44"),
    CountryDialCode("US", "United States", "+1"),
    CountryDialCode("UY", "Uruguay", "+598"),
    CountryDialCode("UZ", "Uzbekistan", "+998"),
    CountryDialCode("VU", "Vanuatu", "+678"),
    CountryDialCode("VA", "Vatican City", "+379"),
    CountryDialCode("VE", "Venezuela", "+58"),
    CountryDialCode("VN", "Vietnam", "+84"),
    CountryDialCode("VI", "U.S. Virgin Islands", "+1340"),
    CountryDialCode("WF", "Wallis and Futuna", "+681"),
    CountryDialCode("EH", "Western Sahara", "+212"),
    CountryDialCode("YE", "Yemen", "+967"),
    CountryDialCode("ZM", "Zambia", "+260"),
    CountryDialCode("ZW", "Zimbabwe", "+263"),
)

@Composable
fun CountryPhoneNumberField(
    selectedCountry: CountryDialCode,
    onCountrySelected: (CountryDialCode) -> Unit,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    label: String,
    testTagPrefix: String,
    imeAction: ImeAction = ImeAction.Next,
    required: Boolean = false,
    errorMessage: String? = null,
) {
    val ext = LocalAviBreedColors.current
    var showCountryPicker by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val filteredCountries = remember(search) {
        val q = search.trim().lowercase(Locale.US)
        if (q.isBlank()) WORLD_COUNTRIES
        else WORLD_COUNTRIES.filter {
            it.name.lowercase(Locale.US).contains(q) ||
                it.dialCode.contains(q) ||
                it.isoCode.lowercase(Locale.US).contains(q)
        }
    }
    val rule = remember(selectedCountry) { phoneRuleForCountry(selectedCountry) }
    val liveValidation = remember(selectedCountry, phoneNumber, required, errorMessage) {
        errorMessage ?: if (phoneNumber.isNotBlank() || required) validatePhoneForCountry(selectedCountry, phoneNumber, required) else null
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = AvibreedFieldShape,
                color = if (showCountryPicker) ext.secondarySurface else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (showCountryPicker) 1.5.dp else 1.dp,
                    color = if (showCountryPicker) MaterialTheme.colorScheme.primary else ext.divider
                ),
                modifier = Modifier
                    .height(56.dp)
                    .padding(top = 6.dp)
                    .clickable { showCountryPicker = !showCountryPicker }
                    .testTag("${testTagPrefix}_country_code_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selectedCountry.flagEmoji,
                        fontSize = 20.sp
                    )
                    Text(
                        text = selectedCountry.dialCode,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = if (showCountryPicker) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.ArrowDropDown,
                        contentDescription = "Select country code",
                        tint = if (showCountryPicker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { input ->
                    val cleaned = input.filter { it.isDigit() || it == ' ' || it == '-' }
                    if (cleaned.filter { it.isDigit() }.length <= rule.maxDigits + 2) {
                        onPhoneNumberChange(cleaned)
                    }
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                placeholder = { Text(rule.example) },
                isError = liveValidation != null && phoneNumber.isNotBlank(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = if (liveValidation != null && phoneNumber.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = imeAction
                ),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_phone_input")
            )
        }

        if (liveValidation != null && phoneNumber.isNotBlank()) {
            Text(
                text = liveValidation,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }

        AnimatedVisibility(visible = showCountryPicker) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.divider),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search country name or +code...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("country_picker_search")
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    ) {
                        items(filteredCountries, key = { it.isoCode + it.dialCode }) { item ->
                            val isCurrent = item.isoCode == selectedCountry.isoCode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCountrySelected(item)
                                        showCountryPicker = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.flagEmoji,
                                    fontSize = 20.sp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.dialCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = ext.divider)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CountryPickerDialog(
    selected: CountryDialCode,
    onSelect: (CountryDialCode) -> Unit,
    onDismiss: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val filteredCountries = remember(search) {
        val q = search.trim().lowercase(Locale.US)
        if (q.isBlank()) WORLD_COUNTRIES
        else WORLD_COUNTRIES.filter {
            it.name.lowercase(Locale.US).contains(q) ||
                it.dialCode.contains(q) ||
                it.isoCode.lowercase(Locale.US).contains(q)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Country & Dial Code",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search country name or +code...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_picker_search")
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 390.dp)
                ) {
                    items(filteredCountries, key = { it.isoCode + it.dialCode }) { item ->
                        val isCurrent = item.isoCode == selected.isoCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.flagEmoji,
                                fontSize = 22.sp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = item.dialCode,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
