package com.example.ui.more

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.theme.LocalAviBreedColors

data class LegalSection(
    val heading: String,
    val body: String,
)

val AVIBREED_TERMS_SECTIONS = listOf(
    LegalSection(
        heading = "1. Acceptance of Terms",
        body = "By creating an AVIBREED account or accessing aviary records inside the app, you agree to these Terms of Service and confirm you are responsible for managing your breeding, health, and sales records accurately."
    ),
    LegalSection(
        heading = "2. Aviary Records & Wildlife Compliance",
        body = "AVIBREED is a record-keeping and breeding management ledger. You are solely responsible for complying with local, national, and CITES regulations covering protected species, leg ringing, quarantine, bird transfers, and commercial sales."
    ),
    LegalSection(
        heading = "3. Pedigree, Genetics & Veterinary Disclaimer",
        body = "Genetics forecasts, COI calculations, candling tips, and incubation timers are informational breeding aids only. They do not replace professional avian veterinary diagnosis, DNA sexing laboratories, or physical nest inspection."
    ),
    LegalSection(
        heading = "4. Team Access & Bird Transfers",
        body = "Aviary owners control team member permissions and may revoke staff access at any time. Initiating a bird transfer shares the selected bird's record and pedigree metadata with the destination aviary."
    ),
    LegalSection(
        heading = "5. Subscriptions & Billing",
        body = "Optional AVIBREED Pro subscriptions are billed through Google Play and automatically renew unless canceled at least 24 hours before the end of the current billing period. Manage or cancel anytime in Google Play Store -> Subscriptions. Active subscribers receive an ad-free experience."
    ),
    LegalSection(
        heading = "6. Account Inactivity & Automatic Deletion",
        body = "You retain ownership of your aviary data and may export a JSON backup or delete your account at any time. To maintain database security and cloud storage hygiene, any account with no active sign-in or aviary synchronization for 60 consecutive days will be automatically deleted."
    )
)

val AVIBREED_PRIVACY_SECTIONS = listOf(
    LegalSection(
        heading = "1. Information We Collect",
        body = "We store your account profile (name, email, optional phone number, language and theme preferences) along with the aviary records you enter: species, birds, pairs, clutches, eggs, chicks, tasks, alarms, inventory, and ledger entries."
    ),
    LegalSection(
        heading = "2. Permissions & Device Features",
        body = "Camera access is requested only when you scan QR codes or attach bird/egg photos. Photo picker access uses Android's privacy-preserving picker. Approximate or precise location is used only to load local aviary weather and outdoor temperature alerts when permitted. Notification permission is used only for your scheduled alarms and daily smart aviary alerts."
    ),
    LegalSection(
        heading = "3. Cloud Sync & Sharing",
        body = "Your records are stored securely in your authenticated Firebase workspace so they persist across sessions and shared team members. Aviary Showcase sharing is strictly opt-in ('Off' by default) and only shares featured listings when you set visibility to Private or Public."
    ),
    LegalSection(
        heading = "4. Advertising & Subscriptions",
        body = "Free-tier users may see ads served by Google AdMob, which may use the Android Advertising ID in accordance with Google's privacy policy and your device's ad settings. Active AVIBREED Pro subscribers (managed via Google Play Billing) do not see ads."
    ),
    LegalSection(
        heading = "5. Data Portability & 60-Day Inactivity Deletion",
        body = "You can export a complete JSON backup of your active aviary or restore from a backup inside Profile settings. Deleting your account permanently removes your user profile and access credentials. Furthermore, accounts inactive for 60 consecutive days without user sign-in or synchronization are automatically deleted."
    ),
    LegalSection(
        heading = "6. Contact Us",
        body = "For privacy questions, support, or data deletion requests, contact us at help.avibreed@gmail.com."
    )
)

@Composable
fun TermsOfServiceScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    LegalDocumentScreen(
        title = "Terms of Service",
        subtitle = "AVIBREED · Effective 2026",
        sections = AVIBREED_TERMS_SECTIONS,
        testTag = "terms_of_service_screen",
        onBack = onBack
    )
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    LegalDocumentScreen(
        title = "Privacy Policy",
        subtitle = "How AVIBREED protects your aviary data",
        sections = AVIBREED_PRIVACY_SECTIONS,
        testTag = "privacy_policy_screen",
        onBack = onBack
    )
}

@Composable
private fun LegalDocumentScreen(
    title: String,
    subtitle: String,
    sections: List<LegalSection>,
    testTag: String,
    onBack: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    AviBreedGradientBackground(modifier = Modifier.fillMaxSize().testTag(testTag)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
            ) {
                MinimalScreenHeader(title = title, onBack = onBack)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(sections, key = { it.heading }) { section ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = section.heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = section.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
