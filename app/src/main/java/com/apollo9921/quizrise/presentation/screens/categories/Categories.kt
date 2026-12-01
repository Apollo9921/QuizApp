package com.apollo9921.quizrise.presentation.screens.categories

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.apollo9921.quizrise.R
import com.apollo9921.quizrise.presentation.components.BottomNavigationBar
import com.apollo9921.quizrise.presentation.navigation.Destination
import com.apollo9921.quizrise.presentation.utils.widthOfScreen
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apollo9921.quizrise.presentation.components.ErrorScreen
import com.apollo9921.quizrise.presentation.components.Loading
import com.apollo9921.quizrise.presentation.components.StreakAndLivesTracker
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoriesRoute(
    navHostController: NavHostController,
    viewModel: CategoriesViewModel = koinViewModel<CategoriesViewModel>()
) {
    val streakUIState = viewModel.streakUIState.collectAsStateWithLifecycle().value
    val tryAgain = { viewModel.fetchUser() }
    val categories = listOf(
        R.string.artsAndLiterature_translatable,
        R.string.filmAndTV_translatable,
        R.string.foodAndDrink_translatable,
        R.string.generalKnowledge_translatable,
        R.string.geography_translatable,
        R.string.history_translatable,
        R.string.music_translatable,
        R.string.science_translatable,
        R.string.societyAndCulture_translatable,
        R.string.sportAndLeisure_translatable
    )
    val context = LocalResources.current
    val navigateToCategory = remember(navHostController, context) {
        { index: Int ->
            val categoryString = context.getString(categories[index])
            navHostController.navigate(
                Destination.LevelDifficulty.passArgument(categoryString)
            )
        }
    }
    val categoriesImages = listOf(
        R.drawable.book,
        R.drawable.movie,
        R.drawable.food,
        R.drawable.knowledge,
        R.drawable.geography,
        R.drawable.history,
        R.drawable.music,
        R.drawable.science,
        R.drawable.society,
        R.drawable.sports
    )

    LaunchedEffect(Unit) {
        viewModel.fetchStreakAndLives()
    }

    CategoriesScreen(
        navHostController = navHostController,
        streakUIState = streakUIState,
        tryAgain = tryAgain,
        navigateToCategory = navigateToCategory,
        categoriesImages = categoriesImages,
        categories = categories
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesScreen(
    navHostController: NavHostController,
    streakUIState: CategoriesViewModel.StreakUIState,
    tryAgain: () -> Unit,
    navigateToCategory: (Int) -> Unit,
    categoriesImages: List<Int>,
    categories: List<Int>
) {
    val screenWidth = widthOfScreen()

    val columnCount = when {
        screenWidth < 600.dp -> 2
        screenWidth < 840.dp -> 3
        else -> 4
    }

    Scaffold(
        topBar = {
            if (streakUIState is CategoriesViewModel.StreakUIState.Success) {
                StreakAndLivesTracker(
                    streakDays = streakUIState.streak,
                    livesCount = streakUIState.lives,
                    onTrackerClick = {
                        navHostController.navigate(
                            Destination.StreakAndLivesTrackerInfo.passArgument(
                                currentStreak = streakUIState.streak,
                                currentLives = streakUIState.lives
                            )
                        )
                    }
                )
            }
        },
        bottomBar = { BottomNavigationBar(navHostController) },
        containerColor = MaterialTheme.colorScheme.primary
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding()
                )
        ) {
            when (streakUIState) {
                is CategoriesViewModel.StreakUIState.Idle -> {
                    Loading()
                }

                is CategoriesViewModel.StreakUIState.Error -> {
                    ErrorScreen(
                        errorMessage = stringResource(id = streakUIState.message),
                        onClick = { tryAgain() }
                    )
                }

                is CategoriesViewModel.StreakUIState.Success -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                        modifier = Modifier
                            .wrapContentHeight()
                            .fillMaxWidth()
                    ) {
                        items(categories.size) { index ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.15f)
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.06f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { navigateToCategory(index) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = categoriesImages[index]),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(0.65f),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = stringResource(id = categories[index]),
                                        color = MaterialTheme.colorScheme.surface,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}