package com.hussein.adhkar.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hussein.adhkar.data.DhikrItem
import com.hussein.adhkar.data.FontScaleOption
import com.hussein.adhkar.data.toArabicDigits
import com.hussein.adhkar.ui.theme.LocalExtendedColors

@Composable
fun CategoryDetailScreen(
    categoryName: String,
    items: List<DhikrItem>,
    countsMap: Map<Int, Int>,
    fontScale: FontScaleOption,
    previousCategoryName: String?,
    nextCategoryName: String?,
    onBackClick: () -> Unit,
    onNavigateCategory: (String) -> Unit,
    onIncrementDhikr: (Int) -> Int,
    onResetSingleDhikr: (Int) -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val listState = rememberLazyListState()

    LaunchedEffect(categoryName) {
        listState.scrollToItem(0)
    }

    val countableItems = items.filter { it.targetCount != null }
    val completedCount = countableItems.count { item ->
        (countsMap[item.id] ?: 0) >= (item.targetCount ?: 1)
    }
    val totalCountable = countableItems.size

    val progressFraction by animateFloatAsState(
        targetValue = if (totalCountable > 0) completedCount.toFloat() / totalCountable.toFloat() else 0f,
        label = "category_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // الشريط العلوي + شريط التقدم
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }

            if (totalCountable > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when {
                        completedCount == 0 -> "لسه ما خلصتش ولا واحد من ${toArabicDigits(totalCountable)}"
                        completedCount >= totalCountable -> "تم بحمد الله (${toArabicDigits(completedCount)}/${toArabicDigits(totalCountable)})"
                        else -> "خلصت ${toArabicDigits(completedCount)} من ${toArabicDigits(totalCountable)}"
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (completedCount >= totalCountable) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = "محفوظ على هذا الجهاز",
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = extendedColors.pillBackground
                )
            }
        }

        // قائمة الأذكار
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = items,
                key = { it.id }
            ) { dhikr ->
                DhikrCard(
                    item = dhikr,
                    currentCount = countsMap[dhikr.id] ?: 0,
                    fontScale = fontScale,
                    onTapCard = { onIncrementDhikr(dhikr.id) },
                    onResetCard = { onResetSingleDhikr(dhikr.id) }
                )
            }
        }

        // شريط التنقل السفلي بين الأقسام
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (previousCategoryName != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigateCategory(previousCategoryName) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "السابق",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = previousCategoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (nextCategoryName != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigateCategory(nextCategoryName) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = nextCategoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Outlined.ChevronLeft,
                            contentDescription = "التالي",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    currentCount: Int,
    fontScale: FontScaleOption,
    onTapCard: () -> Int,
    onResetCard: () -> Unit
) {
    val extendedColors = LocalExtendedColors.current
    val haptic = LocalHapticFeedback.current
    val target = item.targetCount
    val isCompleted = target != null && currentCount >= target

    val containerColor by animateColorAsState(
        targetValue = if (isCompleted) extendedColors.completedCardBackground else MaterialTheme.colorScheme.surface,
        label = "card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isCompleted) extendedColors.completedCardBorder else extendedColors.cardBorder,
        label = "card_border"
    )

    val scaledDhikrFontSize = (21f * fontScale.scale).sp
    val scaledDhikrLineHeight = (38f * fontScale.scale).sp
    val scaledMetaFontSize = (13.5f * fontScale.scale).sp
    val scaledMetaLineHeight = (21f * fontScale.scale).sp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (item.hasCounter) {
                    Modifier.clickable {
                        val next = onTapCard()
                        if (target != null && next == target) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // بوكس العنوان + شارة عدد المرات بلون مميز عن نص الذكر
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    if (item.count != null) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            )
                        ) {
                            Text(
                                text = item.count,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // نص الذكر أو الدعاء حرفياً
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = scaledDhikrFontSize,
                    lineHeight = scaledDhikrLineHeight
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // الملحوظة إن وجدت
            if (!item.note.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.pillBackground
                ) {
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = scaledMetaFontSize,
                            lineHeight = scaledMetaLineHeight
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // المصدر حرفياً تحت الذكر
            Text(
                text = item.source,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = scaledMetaFontSize,
                    lineHeight = scaledMetaLineHeight
                ),
                color = extendedColors.textMuted
            )

            // منطقة العدّاد (تظهر لكل ذكر له عدّاد)
            if (item.hasCounter) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = extendedColors.cardBorder
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // شارة العدّاد أو كلمة "تم"
                    if (isCompleted && target != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "تم",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "تم (${toArabicDigits(currentCount)}/${toArabicDigits(target)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    } else {
                        val counterText = if (target != null) {
                            "${toArabicDigits(currentCount)}/${toArabicDigits(target)}"
                        } else {
                            toArabicDigits(currentCount)
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (currentCount > 0) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                extendedColors.pillBackground
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (currentCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    extendedColors.cardBorder
                                }
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = counterText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (currentCount > 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "أتممت العدد المطلوب" else "اضغط على الكارت تعد",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCompleted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                extendedColors.textMuted
                            }
                        )

                        if (currentCount > 0) {
                            IconButton(
                                onClick = onResetCard,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "تصفير هذا الذكر",
                                    tint = extendedColors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
