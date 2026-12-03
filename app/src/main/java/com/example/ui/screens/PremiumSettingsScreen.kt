package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.UiState
import com.example.data.model.AppThemeStyle
import com.example.data.model.BatBukSticker
import com.example.data.model.PremiumPlan
import com.example.ui.theme.CrimsonEclipsePrimary
import com.example.ui.theme.FrostInkPrimary
import com.example.ui.theme.GoldenBatBrightGold
import com.example.ui.theme.GoldenBatDeepObsidian
import com.example.ui.theme.GoldenBatGold
import com.example.ui.theme.SlateBluePrimary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val privateInfo = (privateInfoState as? UiState.Success)?.data
    val hasPremium = privateInfo?.hasActivePremium() == true
    val activePlan = privateInfo?.currentPlan() ?: PremiumPlan.FREE
    val daysRemaining = privateInfo?.activeDaysRemaining() ?: 0
    val trialClaimed = privateInfo?.trialClaimed == true
    val ghostMode = privateInfo?.ghostModeEnabled == true && hasPremium
    val currentTheme = privateInfo?.activeThemeStyle() ?: AppThemeStyle.CLASSIC_BW

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("premium_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to settings")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("BatBuk GoldenBat", style = MaterialTheme.typography.titleLarge)
                        if (hasPremium) {
                            Spacer(Modifier.width(8.dp))
                            GoldenBatBadge(compact = true)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GoldenBatGold),
                    colors = CardDefaults.cardColors(containerColor = GoldenBatDeepObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("golden_bat_hero_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        GoldenBatDeepObsidian,
                                        Color(0xFF1F1908),
                                        GoldenBatDeepObsidian
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                                    .border(2.dp, GoldenBatBrightGold, CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_bat_emblem),
                                    contentDescription = "BatBuk GoldenBat emblem",
                                    colorFilter = ColorFilter.tint(GoldenBatBrightGold),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasPremium) "${activePlan.title} Active" else "BatBuk GoldenBat",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldenBatBrightGold
                                )
                                Text(
                                    text = if (hasPremium) {
                                        "$daysRemaining day(s) remaining • VIP Emblem unlocked"
                                    } else {
                                        "Start with a 1-month free trial, then $10/month"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE7D9A9)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            PerksChip(text = "👻 Ghost Mode")
                            PerksChip(text = "🎨 Themes")
                            PerksChip(text = "🦇 Stickers")
                        }

                        if (!hasPremium) {
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    val target = if (!trialClaimed) PremiumPlan.TRIAL_1M else PremiumPlan.MONTHLY_10
                                    viewModel.activatePremiumPlan(target)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldenBatBrightGold,
                                    contentColor = GoldenBatDeepObsidian
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_free_trial_button")
                            ) {
                                Text(
                                    text = if (!trialClaimed) {
                                        "Start 1-Month Free Trial ($0 today)"
                                    } else {
                                        "Activate GoldenBat ($10/month)"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Subscription Plans",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            val selectablePlans = listOf(
                PremiumPlan.TRIAL_1M,
                PremiumPlan.MONTHLY_10,
                PremiumPlan.QUARTER_50,
                PremiumPlan.YEARLY_150
            )
            items(selectablePlans, key = { it.name }) { plan ->
                val isCurrent = hasPremium && activePlan == plan
                val isTrialUnavailable = plan == PremiumPlan.TRIAL_1M && trialClaimed && !isCurrent
                PlanTierCard(
                    plan = plan,
                    isCurrent = isCurrent,
                    disabledReason = if (isTrialUnavailable) "Already used" else null,
                    badgeLabel = when (plan) {
                        PremiumPlan.TRIAL_1M -> "START HERE"
                        PremiumPlan.QUARTER_50 -> "SAVE $10"
                        PremiumPlan.YEARLY_150 -> "BEST VALUE"
                        else -> null
                    },
                    onSelect = { viewModel.activatePremiumPlan(plan) }
                )
            }

            if (hasPremium) {
                item {
                    OutlinedButton(
                        onClick = { viewModel.activatePremiumPlan(PremiumPlan.FREE) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("downgrade_free_plan_button")
                    ) {
                        Text("Switch back to Standard Free Plan")
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Ghost Mode (Stealth)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = if (ghostMode) BorderStroke(1.dp, GoldenBatGold) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Enable Ghost Mode", style = MaterialTheme.typography.titleMedium)
                                if (!hasPremium) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = "Premium required",
                                        modifier = Modifier.size(16.dp),
                                        tint = GoldenBatGold
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Hide online presence, suppress typing status, disable blue ticks, and view 24h stories invisibly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = ghostMode,
                            onCheckedChange = { viewModel.toggleGhostMode(it) },
                            modifier = Modifier.testTag("ghost_mode_switch")
                        )
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Free & GoldenBat Themes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Free themes are unlocked for everyone. GoldenBat themes unlock with your 1-Month Free Trial.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(AppThemeStyle.entries, key = { it.name }) { style ->
                        ThemeSwatchCard(
                            style = style,
                            selected = currentTheme == style,
                            unlocked = !style.premiumRequired || hasPremium,
                            onClick = { viewModel.selectThemeStyle(style) }
                        )
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "BatBuk Stickers Pack",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Tap the sticker icon in any chat composer to send BatBuk & GoldenBat stickers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(BatBukSticker.entries, key = { it.id }) { sticker ->
                        val unlocked = !sticker.premiumRequired || hasPremium
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (sticker.premiumRequired) GoldenBatDeepObsidian else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (unlocked && sticker.premiumRequired) GoldenBatGold else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.width(104.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Text(sticker.emoji, fontSize = 30.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = sticker.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (sticker.premiumRequired) GoldenBatBrightGold else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!sticker.premiumRequired) "Free" else if (unlocked) "Unlocked" else "Trial/VIP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) GoldenBatGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerksChip(text: String) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFF2B230B),
        border = BorderStroke(1.dp, GoldenBatGold.copy(alpha = 0.65f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = GoldenBatBrightGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PlanTierCard(
    plan: PremiumPlan,
    isCurrent: Boolean,
    disabledReason: String?,
    badgeLabel: String?,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = if (isCurrent) GoldenBatGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = disabledReason == null, onClick = onSelect)
            .testTag("plan_card_${plan.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (badgeLabel != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = GoldenBatDeepObsidian,
                            border = BorderStroke(1.dp, GoldenBatGold)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldenBatBrightGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = plan.priceLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = plan.billingNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            when {
                isCurrent -> Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Active plan",
                    tint = GoldenBatGold
                )
                disabledReason != null -> Text(
                    text = disabledReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Select plan",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ThemeSwatchCard(
    style: AppThemeStyle,
    selected: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    val swatchColors = when (style) {
        AppThemeStyle.CLASSIC_BW -> Color.Black to Color.White
        AppThemeStyle.SLATE_FREE -> SlateBluePrimary to Color(0xFFE2E8F0)
        AppThemeStyle.ROYAL_ICE_FREE -> FrostInkPrimary to Color(0xFFDBEAFE)
        AppThemeStyle.GOLDEN_BAT -> GoldenBatDeepObsidian to GoldenBatBrightGold
        AppThemeStyle.CRIMSON_ECLIPSE -> CrimsonEclipsePrimary to Color(0xFFFAD8DF)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .width(146.dp)
            .clickable(onClick = onClick)
            .testTag("theme_card_${style.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(swatchColors.first)
                            .border(1.dp, Color.Gray, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(swatchColors.second)
                            .border(1.dp, Color.Gray, CircleShape)
                    )
                }
                if (selected) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Selected theme",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (!unlocked) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Premium theme",
                        tint = GoldenBatGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = style.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (!style.premiumRequired) "Free Theme" else if (unlocked) "GoldenBat Theme" else "1-Mo Trial / VIP",
                style = MaterialTheme.typography.labelSmall,
                color = if (style.premiumRequired) GoldenBatGold else MaterialTheme.colorScheme.primary
            )
        }
    }
}
