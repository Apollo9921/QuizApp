package com.apollo9921.quizrise.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apollo9921.quizrise.presentation.core.QuizAppTheme
import com.apollo9921.quizrise.presentation.core.White
import com.apollo9921.quizrise.presentation.utils.componentSizeByScreen
import com.apollo9921.quizrise.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EurekaSecondChanceBottomSheet(
    isVisible: Boolean,
    availableLives: Int,
    onUseLifeClick: () -> Unit,
    onContinueClick: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val heartColor = Color(0xFFF87171)
    val hasLives = availableLives > 0

    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            containerColor = MaterialTheme.colorScheme.primary,
            scrimColor = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = White.copy(alpha = 0.4f))
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp, top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(White.copy(alpha = 0.08f))
                        .border(1.dp, White.copy(alpha = 0.15f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = if (hasLives) heartColor else White.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (availableLives == 1) stringResource(R.string.one_live_available) else stringResource(R.string.more_lives_available, availableLives),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = White.copy(alpha = 0.9f)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = heartColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, heartColor.copy(alpha = 0.4f)),
                    modifier = Modifier.size(componentSizeByScreen(baseSize = 68.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = heartColor,
                            modifier = Modifier.size(componentSizeByScreen(baseSize = 34.dp))
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.second_chance),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.second_chance_description),
                        style = MaterialTheme.typography.labelMedium,
                        color = White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onUseLifeClick,
                    enabled = hasLives,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(componentSizeByScreen(baseSize = 54.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = White,
                        disabledContainerColor = White.copy(alpha = 0.12f),
                        disabledContentColor = White.copy(alpha = 0.4f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = if (hasLives) heartColor else White.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.use_life_option1),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onContinueClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(componentSizeByScreen(baseSize = 50.dp)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, White.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.use_life_option2),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Preview(name = "Portrait - With Lives", showBackground = true, showSystemUi = true)
@Composable
private fun EurekaBottomSheetPortraitPreview() {
    QuizAppTheme {
        EurekaSecondChanceBottomSheet(
            isVisible = true,
            availableLives = 3,
            onUseLifeClick = {},
            onContinueClick = {},
            onDismissRequest = {}
        )
    }
}

@Preview(
    name = "Landscape - With Lives",
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape"
)
@Composable
private fun EurekaBottomSheetLandscapePreview() {
    QuizAppTheme {
        EurekaSecondChanceBottomSheet(
            isVisible = true,
            availableLives = 1,
            onUseLifeClick = {},
            onContinueClick = {},
            onDismissRequest = {}
        )
    }
}