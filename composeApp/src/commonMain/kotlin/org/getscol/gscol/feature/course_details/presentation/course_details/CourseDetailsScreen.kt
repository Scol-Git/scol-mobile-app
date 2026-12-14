package org.getscol.gscol.feature.course_details.presentation.course_details

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.getscol.gscol.BuildKonfig
import org.getscol.gscol.core.helper.iso4217CurrencySymbol
import org.getscol.gscol.core.helper.toNavJson
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.core.presentation.components.HorizontalPaddingBleed
import org.getscol.gscol.core.presentation.components.KeyValueRow
import org.getscol.gscol.core.presentation.components.PrimaryButton
import org.getscol.gscol.core.presentation.components.ReadMoreText
import org.getscol.gscol.core.presentation.components.ScrollableTabs
import org.getscol.gscol.core.presentation.components.SectionHeader
import org.getscol.gscol.feature.course_details.domain.model.AboutUs
import org.getscol.gscol.feature.course_details.domain.model.CampusLifeItem
import org.getscol.gscol.feature.course_details.domain.model.CourseLocation
import org.getscol.gscol.feature.course_details.domain.model.FeeItems
import org.getscol.gscol.feature.course_details.domain.model.InfoMetaData
import org.getscol.gscol.feature.course_details.presentation.components.CampusLifeCard
import org.getscol.gscol.feature.course_details.presentation.components.CourseOverviewCard
import org.getscol.gscol.feature.course_details.presentation.components.LocationMapCard
import org.getscol.gscol.feature.course_details.presentation.components.googleMapsOpenUrl
import org.getscol.gscol.feature.course_details.presentation.components.googleStaticMapImageUrl
import org.getscol.gscol.feature.course_details.presentation.components.normalizeCoordinatesLink
import org.getscol.gscol.feature.course_details.presentation.components.parseLatLngFromMapsUrl
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.getscol.gscol.navigation.Route.ApplicationFormRoute
import org.getscol.gscol.navigation.Route.Login
import org.getscol.gscol.theme.appColors
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.about_us
import scol.composeapp.generated.resources.academic_requirements
import scol.composeapp.generated.resources.application_fee
import scol.composeapp.generated.resources.available
import scol.composeapp.generated.resources.campus_life
import scol.composeapp.generated.resources.cd_course_hero_image
import scol.composeapp.generated.resources.close
import scol.composeapp.generated.resources.course_details
import scol.composeapp.generated.resources.fees_and_scholarships
import scol.composeapp.generated.resources.initial_deposit
import scol.composeapp.generated.resources.intake_dates
import scol.composeapp.generated.resources.intakes
import scol.composeapp.generated.resources.location
import scol.composeapp.generated.resources.read_more
import scol.composeapp.generated.resources.scholarships
import scol.composeapp.generated.resources.tab_about_us
import scol.composeapp.generated.resources.tuition_fees
import scol.composeapp.generated.resources.video_number
import kotlin.math.abs
import kotlin.math.roundToInt

private val DEFAULT_TAB_TITLES = listOf(
    Res.string.tab_about_us,
    Res.string.campus_life,
    Res.string.location,
    Res.string.academic_requirements,
    Res.string.fees_and_scholarships,
    Res.string.intake_dates,
)

private val SECTION_COUNT = DEFAULT_TAB_TITLES.size

private const val TAB_SCROLL_BASE_MS = 280
private const val TAB_SCROLL_MS_PER_DP = 0.45f
private const val TAB_SCROLL_MAX_MS = 900

private fun tabScrollDurationMillis(travelDp: Float): Int =
    (TAB_SCROLL_BASE_MS + travelDp * TAB_SCROLL_MS_PER_DP)
        .toInt()
        .coerceAtMost(TAB_SCROLL_MAX_MS)

@Composable
fun CourseDetailsScreenRoot(
    courseId: String,
    navigator: Navigator,
    viewModel: CourseDetailsViewModel = koinViewModel(
        key = "CourseDetails-$courseId",
        parameters = { parametersOf(courseId) }
    ),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is CourseDetailsUiEffect.NavigateBack -> navigator.navigateBack()
                is CourseDetailsUiEffect.ApplyNow ->  {
                    navigator.navigateTo(ApplicationFormRoute(courseDetails = state.courseDetails.toNavJson()))
                }

                is CourseDetailsUiEffect.RedirectToLogin -> {
                    navigator.navigateTo(Login)
                }
            }
        }
    }

    val uriHandler = LocalUriHandler.current
    CourseDetailsScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = navigator::navigateBack,
        onCampusLifeItemClick = { item ->
            when {
                !item.videoUrl.isNullOrBlank() ->
                    navigator.navigateTo(
                        Route.CourseVideoPlayer(
                            title = item.title,
                            videoUrl = item.videoUrl
                        )
                    )
            }
        },
        onOpenMapsUrl = { url -> uriHandler.openUri(url) },
    )
}

@Composable
fun CourseDetailsScreen(
    state: CourseDetailsState,
    onAction: (CourseDetailsAction) -> Unit,
    onBack: () -> Unit,
    onCampusLifeItemClick: (CampusLifeItem) -> Unit = {},
    onOpenMapsUrl: (String) -> Unit = {},
) {
    BaseScreen(
        title = stringResource(Res.string.course_details),
        onBackPress = onBack,
        showLoader = state.isLoading,
    ) { paddingValues ->
        // The initial load is covered by BaseScreen's loader; nothing renders until data arrives.
        val details = state.courseDetails ?: return@BaseScreen
        val scrollState = rememberScrollState()
        val tabsRowScrollState = rememberScrollState()
        val colors = appColors()
        val selectedInfoMeta = remember { mutableStateOf<InfoMetaData?>(null) }
        val metaByKey = remember(details.meta) { details.meta.associateBy { it.infoKey } }
        val defaultTabTitles = DEFAULT_TAB_TITLES.map { stringResource(it) }
        val tabTitles = remember(details.tabs, defaultTabTitles) {
            details.tabs.map { it.label }.ifEmpty { defaultTabTitles }
        }
        /* Each section's top measured in scroll-content pixels. A plain array because it is
           written during layout on every scroll frame and is only read when a tab is tapped. */
        val sectionOffsets = remember { IntArray(SECTION_COUNT) }
        /* Window y of the scroll viewport top, used to convert on-screen positions to content offsets. */
        val viewportTop = remember { mutableStateOf(0f) }
        val tabsHeight = remember { mutableStateOf(0) }
        val tabsPinned = remember { mutableStateOf(false) }
        val tabsEnabled = remember { mutableStateOf(false) }
        val sectionModifiers = remember {
            List(SECTION_COUNT) { index ->
                Modifier.onGloballyPositioned { coords ->
                    sectionOffsets[index] =
                        (coords.positionInWindow().y - viewportTop.value + scrollState.value)
                            .roundToInt()
                }
            }
        }

        val density = LocalDensity.current
        LaunchedEffect(state.selectedTabIndex, tabsEnabled.value) {
            if (!tabsEnabled.value) return@LaunchedEffect
            val index = state.selectedTabIndex
            if (index in 0 until SECTION_COUNT) {
                // Land the section just below the pinned tab strip instead of behind it.
                val target = (sectionOffsets[index] - tabsHeight.value).coerceAtLeast(0)
                val travelDp = with(density) { abs(target - scrollState.value).toDp().value }
                scrollState.animateScrollTo(
                    value = target,
                    animationSpec = tween(
                        durationMillis = tabScrollDurationMillis(travelDp),
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }

        val onTabSelected: (Int) -> Unit = { index ->
            tabsEnabled.value = true
            onAction(CourseDetailsAction.TabSelected(index))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.customSurface),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { viewportTop.value = it.positionInWindow().y },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                ) {
                    BannerImage(imageUrl = details.university.uniCoverImageUrl.orEmpty())
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .offset(y = (-80).dp),
                    ) {
                    CourseOverviewCard(
                        courseName = details.courseName,
                        ranking = details.ranking,
                        universityName = details.university.uniName,
                        universityLogoUrl = details.university.uniLogoUrl.orEmpty(),
                        tags = details.tags,
                        onRankingInfoClick = if (details.ranking?.hasInfo == true) {
                            {
                                details.ranking.infoKey?.let { selectedInfoMeta.value = metaByKey[it] }
                            }
                        } else null,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier.onGloballyPositioned { coords ->
                            tabsHeight.value = coords.size.height
                            tabsPinned.value = coords.positionInWindow().y <= viewportTop.value
                        },
                    ) {
                        ScrollableTabs(
                            tabs = tabTitles,
                            selectedIndex = state.selectedTabIndex,
                            onTabSelected = onTabSelected,
                            horizontalOutdent = 20.dp,
                            scrollLeadingPadding = 20.dp,
                            scrollTrailingPadding = 20.dp,
                            scrollState = tabsRowScrollState,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[0]) {
                        AboutUsSection(aboutUs = details.aboutUs)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[1]) {
                        CampusLifeSection(
                            items = details.campusLife?.videoUrls.orEmpty().mapIndexed { index, url ->
                                CampusLifeItem(
                                    title = stringResource(Res.string.video_number, index + 1),
                                    thumbnailUrl = null,
                                    duration = null,
                                    count = null,
                                    isVideo = true,
                                    videoUrl = url,
                                )
                            },
                            onItemClick = onCampusLifeItemClick,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[2]) {
                        LocationSection(
                            location = details.location,
                            onOpenMapsUrl = onOpenMapsUrl,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[3]) {
                        SectionHeader(
                            title = stringResource(Res.string.academic_requirements),
                            showInfoIcon = details.academicRequirements?.infoKey
                                ?.let { metaByKey[it]?.information?.isNotEmpty() == true } == true,
                            onInfoClick = {
                                details.academicRequirements?.infoKey?.let {
                                    selectedInfoMeta.value = metaByKey[it]
                                }
                            },
                        )
                        details.academicRequirements?.requirements?.degreeRequirements.orEmpty()
                            .forEach { req ->
                                KeyValueRow(
                                    label = req.degreeName.orEmpty().plus(" (" + req.label + ")"),
                                    value = req.minValue.orEmpty(),
                                )
                            }
                        details.academicRequirements?.requirements?.englishRequirements.orEmpty()
                            .forEach { req ->
                                KeyValueRow(
                                    label = req.testName.orEmpty(),
                                    value = listOfNotNull(
                                        req.minOverallValue,
                                        req.minSectionValue,
                                    ).joinToString(" / "),
                                )
                            }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[4]) {
                        SectionHeader(
                            title = stringResource(Res.string.fees_and_scholarships),
                            showInfoIcon = details.feesAndScholarships?.infoKey
                                ?.let { metaByKey[it]?.information?.isNotEmpty() == true } == true,
                            onInfoClick = {
                                details.feesAndScholarships?.infoKey?.let {
                                    selectedInfoMeta.value = metaByKey[it]
                                }
                            },
                        )
                        details.feesAndScholarships?.items?.tuitionFees?.let { tf ->
                            val amount = tf.amount.orEmpty()
                            val currencyCode = tf.currency.orEmpty()
                            val currencyLabel =
                                currencyCode.ifBlank { null }?.let { iso4217CurrencySymbol(it) }
                            val frequency = tf.frequency.orEmpty()
                            KeyValueRow(
                                label = stringResource(Res.string.tuition_fees),
                                value = listOfNotNull(
                                    listOfNotNull(
                                        currencyLabel,
                                        amount.ifBlank { null }).joinToString(" ").ifBlank { null },
                                    frequency.ifBlank { null },
                                ).joinToString(" / "),
                            )
                        }
                        details.feesAndScholarships?.items?.initialDeposit?.let { dep ->
                            KeyValueRow(label = stringResource(Res.string.initial_deposit), value = dep)
                        }
                        details.feesAndScholarships?.items?.applicationFee?.let { fee ->
                            KeyValueRow(label = stringResource(Res.string.application_fee), value = fee)
                        }
                        if (details.feesAndScholarships?.items.hasScholarshipInfo()) {
                            KeyValueRow(
                                label = stringResource(Res.string.scholarships),
                                value = stringResource(Res.string.available),
                                valueColor = colors.customPrimary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = sectionModifiers[5]) {
                        SectionHeader(
                            title = stringResource(Res.string.intake_dates),
                            showInfoIcon = details.intakeDates?.infoKey
                                ?.let { metaByKey[it]?.information?.isNotEmpty() == true } == true,
                            onInfoClick = {
                                details.intakeDates?.infoKey?.let {
                                    selectedInfoMeta.value = metaByKey[it]
                                }
                            },
                        )
                        KeyValueRow(
                            stringResource(Res.string.intakes),
                            details.intakeDates?.intakes.orEmpty().joinToString(", ")
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    }
                }
                if (tabsPinned.value) {
                    ScrollableTabs(
                        tabs = tabTitles,
                        selectedIndex = state.selectedTabIndex,
                        onTabSelected = onTabSelected,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(colors.customSurface)
                            .padding(horizontal = 20.dp),
                        horizontalOutdent = 20.dp,
                        scrollLeadingPadding = 20.dp,
                        scrollTrailingPadding = 20.dp,
                        scrollState = tabsRowScrollState,
                    )
                }
            }
            PrimaryButton(
                enabled = state.buttonShouldEnable(),
                text = state.applyBtnTextMsg(),
                onClick = { onAction(CourseDetailsAction.ApplyNow) },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 24.dp),
            )
        }
        InfoMetaDialog(
            meta = selectedInfoMeta.value,
            onDismiss = { selectedInfoMeta.value = null },
        )
    }
}

@Composable
private fun InfoMetaDialog(
    meta: InfoMetaData?,
    onDismiss: () -> Unit,
) {
    if (meta == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.close))
            }
        },
        title = {
            Text(
                text = meta.title,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                meta.information.forEachIndexed { index, block ->
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    val subtitle = block.subtitle
                    val hasSubtitle = !subtitle.isNullOrBlank()
                    val descriptions = block.description

                    when {
                        hasSubtitle -> {
                            InfoBulletLine(
                                text = subtitle,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (descriptions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                descriptions.forEach { line ->
                                    InfoBulletLine(
                                        text = line,
                                        modifier = Modifier.padding(start = 12.dp),
                                    )
                                }
                            }
                        }

                        else -> {
                            descriptions.forEach { line ->
                                InfoBulletLine(text = line)
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun InfoBulletLine(
    text: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "• ",
            fontWeight = fontWeight,
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontWeight = fontWeight,
        )
    }
}

@Composable
private fun BannerImage(imageUrl: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(color = Color.Gray),
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = stringResource(Res.string.cd_course_hero_image),
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun AboutUsSection(aboutUs: AboutUs?) {
    SectionHeader(title = stringResource(Res.string.about_us))
    Spacer(modifier = Modifier.height(8.dp))
    val text = aboutUs?.description?.joinToString("\n\n").orEmpty()
    ReadMoreText(text = text, readMoreLabel = stringResource(Res.string.read_more))
}

@Composable
private fun CampusLifeSection(
    items: List<CampusLifeItem>,
    onItemClick: (CampusLifeItem) -> Unit,
) {
    SectionHeader(title = stringResource(Res.string.campus_life))
    Spacer(modifier = Modifier.height(12.dp))
    HorizontalPaddingBleed(outdent = 20.dp) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
            items(
                items = items,
                key = { it.title },
            ) { item ->
                val hasUrl = !item.videoUrl.isNullOrBlank()
                CampusLifeCard(
                    item = item,
                    modifier = Modifier.width(200.dp),
                    onClick = if (hasUrl) {
                        { onItemClick(item) }
                    } else null,
                )
            }
        }
    }
}

@Composable
private fun LocationSection(
    location: CourseLocation?,
    onOpenMapsUrl: (String) -> Unit,
) {
    SectionHeader(title = stringResource(Res.string.location))
    Spacer(modifier = Modifier.height(12.dp))
    val coords = location?.coordinates
    val link =
        coords?.link?.trim()?.takeIf { it.isNotEmpty() }?.let { normalizeCoordinatesLink(it) }
    val parsedFromLink = remember(link) { link?.let { parseLatLngFromMapsUrl(it) } }
    val latitude = coords?.latitude ?: parsedFromLink?.first
    val longitude = coords?.longitude ?: parsedFromLink?.second
    val openUrl = link
        ?: if (latitude != null && longitude != null) googleMapsOpenUrl(
            latitude,
            longitude
        ) else null
    val mapImageUrl = remember(latitude, longitude) {
        if (latitude != null && longitude != null) {
            googleStaticMapImageUrl(latitude, longitude, BuildKonfig.GOOGLE_MAPS_API_KEY)
        } else {
            null
        }
    }
    LocationMapCard(
        mapImageUrl = mapImageUrl,
        onClick = openUrl?.let { url -> { onOpenMapsUrl(url) } },
    )
}

private fun FeeItems?.hasScholarshipInfo(): Boolean {
    if (this == null) return false
    val s = scholarshipDetails
    val structured = s != null && sequenceOf(
        s.scholarshipName,
        s.scholarshipAmount,
        s.currency,
        s.scholarshipType,
    ).any { !it.isNullOrBlank() }
    val textFromApi = !scholarshipsText.isNullOrBlank()
    return structured || textFromApi
}
