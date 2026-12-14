@file:OptIn(ExperimentalTime::class)

package org.getscol.gscol.feature.consultant.presentation.details

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.feature.consultant.domain.model.Certification
import org.getscol.gscol.feature.consultant.domain.model.ConsultantModel
import org.getscol.gscol.feature.consultant.domain.model.OfficeHours
import org.getscol.gscol.feature.consultant.domain.model.isOpenNow
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.theme.ScolTheme
import org.getscol.gscol.theme.appColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import scol.composeapp.generated.resources.book
import scol.composeapp.generated.resources.call
import scol.composeapp.generated.resources.email
import scol.composeapp.generated.resources.email_header
import scol.composeapp.generated.resources.office_hours_header
import scol.composeapp.generated.resources.phone_header
import scol.composeapp.generated.resources.show_less
import scol.composeapp.generated.resources.unavailable
import kotlin.time.ExperimentalTime
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.about_header
import scol.composeapp.generated.resources.available_now
import scol.composeapp.generated.resources.cd_photo_of
import scol.composeapp.generated.resources.certificate_id_header
import scol.composeapp.generated.resources.certification_header
import scol.composeapp.generated.resources.certified_role
import scol.composeapp.generated.resources.consultant_profile
import scol.composeapp.generated.resources.contact_header
import scol.composeapp.generated.resources.fardeen_ishaque
import scol.composeapp.generated.resources.issued_header
import scol.composeapp.generated.resources.issuer_certified
import scol.composeapp.generated.resources.raihan_ul_islam
import scol.composeapp.generated.resources.read_more_inline
import scol.composeapp.generated.resources.role_header
import scol.composeapp.generated.resources.shafayat_jamil
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ConsultantDetailsScreenRoot(
    consultantId: String,
    navigator: Navigator,
    viewModel: ConsultantDetailsViewModel = koinViewModel(
        key = "ConsultantDetails-$consultantId",
        parameters = { parametersOf(consultantId) },
    ),
) {
    val uriHandler = LocalUriHandler.current
    val state by viewModel.state.collectAsState()
    ConsultantDetailsScreen(
        state = state,
        onBack = navigator::navigateBack,
        onBookSession = {
            val url = state.consultant?.bookingUrl?.trim().orEmpty()
            if (url.isNotEmpty()) {
                try {
                    uriHandler.openUri(url)
                } catch (_: Exception) {
                }
            }
        },
    )
}

@Composable
fun ConsultantDetailsScreen(
    state: ConsultantDetailsState,
    onBack: () -> Unit,
    onBookSession: () -> Unit
) {
    val colors = appColors()
    val uriHandler = LocalUriHandler.current
    BaseScreen(
        title = stringResource(Res.string.consultant_profile),
        bgColorContent = colors.customSurface,
        onBackPress = onBack,
        showLoader = state.isLoading,
    ) {
        if (state.consultant == null) return@BaseScreen

        val consultant = state.consultant
        /// get image resource
        val imageResource = when (consultant.image) {
            "raihan_ul_islam" -> painterResource(Res.drawable.raihan_ul_islam)
            "fardeen_ishaque" -> painterResource(Res.drawable.fardeen_ishaque)
            "shafayat_jamil" -> painterResource(Res.drawable.shafayat_jamil)
            else -> painterResource(Res.drawable.raihan_ul_islam)
        }
        val onCall = {
            try {
                uriHandler.openUri(telUri(consultant.phone))
            } catch (_: Exception) {
            }
        }
        val onEmail = {
            try {
                uriHandler.openUri(mailtoUri(consultant.email))
            } catch (_: Exception) {
            }
        }

        val isAvailable = remember(consultant.officeHours) {
            consultant.officeHours.isOpenNow()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            ConsultantIdentityCard(
                consultant = consultant,
                image = imageResource,
                progress = rememberEntranceProgress(delayMillis = 0),
                isAvailable = isAvailable,
                onBookSession = onBookSession,
                onCall = onCall,
                onEmail = onEmail,
            )

            Spacer(modifier = Modifier.height(20.dp))

            ConsultantAboutSection(
                bio = consultant.bio,
                progress = rememberEntranceProgress(delayMillis = 120),
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Certification ─────────────────────────────────────────────────
            ProfileSectionHeader(stringResource(Res.string.certification_header))
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colors.customBackground),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.customPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = consultant.certification.issuedBy.uppercase(),
                            fontSize = 10.sp,
                            color = colors.customInfo,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = consultant.certification.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.customPrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                            Column {
                                Text(
                                    text = stringResource(Res.string.issued_header),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.customInfo,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = consultant.certification.issuedDate,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.customPrimaryText
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(Res.string.role_header),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.customInfo,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = stringResource(Res.string.certified_role, consultant.certification.role),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.customPrimaryText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.certificate_id_header),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.customInfo,
                            letterSpacing = 0.8.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.customPrimary.copy(alpha = 0.1f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = consultant.certification.certificateCode,
                                fontSize = 12.sp,
                                color = colors.customPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Contact ───────────────────────────────────────────────────────
            ProfileSectionHeader(stringResource(Res.string.contact_header))
            Spacer(modifier = Modifier.height(8.dp))

            ContactRow(
                icon = Icons.Default.Phone,
                label = stringResource(Res.string.phone_header),
                value = consultant.phone,
                onClick = onCall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ContactRow(
                icon = Icons.Default.Email,
                label = stringResource(Res.string.email_header),
                value = consultant.email,
                onClick = onEmail,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ContactRow(
                icon = Icons.Default.Schedule,
                label = stringResource(Res.string.office_hours_header),
                value = consultant.officeHours.label,
                onClick = null,
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Profile header ───────────────────────────────────────────────────────────

/**
 * Fades + lifts a block into place once, right after it first composes.
 * [delayMillis] staggers sibling blocks so the header builds up top-down.
 */
@Composable
private fun rememberEntranceProgress(delayMillis: Int): Float {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(
            durationMillis = 420,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "entrance_progress",
    )
    return progress
}

private fun Modifier.entrance(progress: Float, lift: Dp = 16.dp): Modifier = graphicsLayer {
    alpha = progress
    translationY = (1f - progress) * lift.toPx()
}

@Composable
private fun ConsultantIdentityCard(
    consultant: ConsultantModel,
    image: Painter,
    progress: Float,
    isAvailable: Boolean,
    onBookSession: () -> Unit,
    onCall: () -> Unit,
    onEmail: () -> Unit,
) {
    val colors = appColors()
    Card(
        modifier = Modifier.fillMaxWidth().entrance(progress),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.customBackground),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedConsultantAvatar(
                image = image,
                name = consultant.name,
                isAvailable = isAvailable,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = consultant.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.customPrimaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Designation pill
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.customPrimary.copy(alpha = 0.1f)
            ) {
                Text(
                    text = consultant.title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.customPrimary,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = colors.customInfo,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = consultant.organization,
                    fontSize = 13.sp,
                    color = colors.customPrimaryText,
                    fontWeight = FontWeight.Bold
                )
            }

            if (consultant.isCertified) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = colors.customSuccess,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(Res.string.issuer_certified, consultant.certification.issuedBy),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.customSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ConsultantQuickActions(
                onBookSession = onBookSession,
                onCall = onCall,
                onEmail = onEmail,
            )
        }
    }
}

/**
 * Booking lives here, in the header, so the primary action is reachable the
 * moment the profile opens — no scrolling and no detached bottom bar.
 * Call and email sit beside it as secondary, tonal actions.
 */
@Composable
private fun ConsultantQuickActions(
    onBookSession: () -> Unit,
    onCall: () -> Unit,
    onEmail: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickAction(
            icon = Icons.Default.Phone,
            label = stringResource(Res.string.call),
            onClick = onCall,
            modifier = Modifier.weight(1f),
        )
        QuickAction(
            icon = Icons.Default.Email,
            label = stringResource(Res.string.email),
            onClick = onEmail,
            modifier = Modifier.weight(1f),
        )
        QuickAction(
            icon = Icons.Default.CalendarMonth,
            label = stringResource(Res.string.book),
            onClick = onBookSession,
            modifier = Modifier.weight(1.4f),
            isPrimary = true,
        )
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
) {
    val colors = appColors()
    val container =
        if (isPrimary) colors.customPrimary else colors.customPrimary.copy(alpha = 0.08f)
    val content = if (isPrimary) Color.White else colors.customPrimary

    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = container,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = content,
                maxLines = 1,
            )
        }
    }
}

/**
 * Avatar with a slowly sweeping accent ring and a breathing halo, so the profile
 * reads as live rather than a static headshot. An "Available" pill sits on the
 * bottom edge with its own pulsing status dot.
 */
@Composable
private fun AnimatedConsultantAvatar(image: Painter, name: String, isAvailable: Boolean) {
    val colors = appColors()
    val accent = if (isAvailable) colors.customPrimary else colors.customInfo
    val transition = rememberInfiniteTransition(label = "avatar_activity")

    val ringRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing)),
        label = "ring_rotation",
    )
    val haloScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale",
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha",
    )

    Box(
        modifier = Modifier.size(width = 150.dp, height = 144.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Breathing halo — only while the consultant is actually in office
        if (isAvailable) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                        alpha = haloAlpha
                    }
                    .background(colors.customPrimary, CircleShape)
            )
        }

        // Sweeping accent ring
        Box(
            modifier = Modifier
                .size(124.dp)
                .drawBehind {
                    val stroke = 3.dp.toPx()
                    val radius = (size.minDimension - stroke) / 2f
                    if (isAvailable) {
                        rotate(ringRotation) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color.Transparent,
                                        colors.customPrimary.copy(alpha = 0.15f),
                                        colors.customPrimary,
                                        Color.Transparent,
                                    )
                                ),
                                radius = radius,
                                style = Stroke(width = stroke),
                            )
                        }
                    } else {
                        drawCircle(
                            color = accent.copy(alpha = 0.35f),
                            radius = radius,
                            style = Stroke(width = stroke),
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = image,
                contentDescription = stringResource(Res.string.cd_photo_of, name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .background(colors.customSecondaryContainer)
            )
        }

        // Status pill on the bottom edge, driven by the office-hours window
        val statusColor = if (isAvailable) colors.customSuccess else colors.customInfo
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.customBackground,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        // The dot only pulses when there is someone there to answer.
                        .graphicsLayer { alpha = if (isAvailable) 1f - haloAlpha else 1f }
                        .background(statusColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isAvailable) stringResource(Res.string.available_now) else stringResource(Res.string.unavailable),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    letterSpacing = 0.3.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ConsultantAboutSection(bio: String, progress: Float) {
    val colors = appColors()
    var expanded by remember { mutableStateOf(false) }
    val isCollapsible = bio.length > AboutCollapseThreshold

    Column(modifier = Modifier.fillMaxWidth().entrance(progress)) {
        ProfileSectionHeader(stringResource(Res.string.about_header))
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.customBackground),
        ) {
            Column(modifier = Modifier.padding(14.dp).animateContentSize()) {
                Text(
                    text = bio,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = colors.customPrimaryText.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    maxLines = if (expanded || !isCollapsible) Int.MAX_VALUE else AboutCollapsedLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isCollapsible) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (expanded) stringResource(Res.string.show_less) else stringResource(Res.string.read_more_inline),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.customPrimary,
                        modifier = Modifier.clickable { expanded = !expanded }
                    )
                }
            }
        }
    }
}

private const val AboutCollapseThreshold = 180
private const val AboutCollapsedLines = 4

@Composable
private fun ProfileSectionHeader(label: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = appColors().customPrimary,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        HorizontalDivider(modifier = Modifier.weight(1f), color = appColors().customPrimary)
    }
}

@Composable
private fun ContactRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = appColors().customBackground),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(appColors().customPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = appColors().customPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = appColors().customInfo,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = value,
                    fontSize = 13.sp,
                    color = appColors().customPrimaryText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun telUri(phone: String): String =
    "tel:${phone.filter { it.isDigit() || it == '+' }.ifEmpty { phone }}"

private fun mailtoUri(email: String): String = "mailto:${email.trim()}"

// ── Previews ─────────────────────────────────────────────────────────────────

private val previewConsultant = ConsultantModel(
    id = "1",
    name = "Md. Raihan Ul Islam",
    image = "raihan_ul_islam",
    title = "Education Consultant",
    organization = "SCOL",
    initials = "MR",
    isCertified = true,
    email = "raihan.getscol@gmail.com",
    phone = "+8801403024105",
    bookingUrl = "https://calendly.com/erf-me4/30min",
    officeHours = OfficeHours.scolDefault(),
    education = "BSc in EEE, East West University",
    bio = "Md. Raihan specializes in guiding students through the application process " +
        "for top-tier universities in the UK and Australia. He is fluent in Bangla, Hindi, " +
        "and English, enabling him to provide personalized support throughout their " +
        "academic journey.",
    languages = listOf("Bangla", "Hindi", "English"),
    destinations = listOf("UK", "Australia"),
    certification = Certification(
        issuedBy = "British Council",
        title = "UK Agent & Counsellor Training Certificate",
        issuedDate = "09 April 2026",
        role = "Agent",
        certificateCode = "104930"
    )
)

@Preview(showBackground = true)
@Composable
private fun ConsultantDetailsScreenPreview() {
    ScolTheme {
        ConsultantDetailsScreen(
            state = ConsultantDetailsState(consultant = previewConsultant),
            onBack = {},
            onBookSession = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConsultantDetailsScreenLoadingPreview() {
    ScolTheme {
        ConsultantDetailsScreen(
            state = ConsultantDetailsState(isLoading = true),
            onBack = {},
            onBookSession = {},
        )
    }
}
