package com.example.bittycity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bittycity.ui.screens.CharacterCreatorScreen
import com.example.bittycity.ui.screens.GameScreen
import com.example.bittycity.ui.screens.HeroRosterScreen
import com.example.bittycity.ui.theme.BittyCityTheme
import com.example.bittycity.viewmodel.BittyCityViewModel

private object Routes {
    const val HERO_ROSTER = "hero_roster"
    const val CHARACTER_CREATOR = "character_creator"
    const val PLAY = "play"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            BittyCityTheme {
                val vm: BittyCityViewModel = viewModel()
                val navController = rememberNavController()
                val heroes by vm.heroes.collectAsStateWithLifecycle()
                val selectedHero by vm.selectedHero.collectAsStateWithLifecycle()
                val draft by vm.draft.collectAsStateWithLifecycle()
                val hasUnsaved by vm.hasUnsavedChanges.collectAsStateWithLifecycle()
                val canUndo by vm.canUndo.collectAsStateWithLifecycle()
                val canRedo by vm.canRedo.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = Routes.HERO_ROSTER
                ) {
                    composable(Routes.HERO_ROSTER) {
                        HeroRosterScreen(
                            assetManager = vm.assetManager,
                            heroes = heroes,
                            selectedHero = selectedHero,
                            onSelectHero = vm::selectHero,
                            onPlay = { navController.navigate(Routes.PLAY) },
                            onNewHero = {
                                vm.startNewHero()
                                navController.navigate(Routes.CHARACTER_CREATOR)
                            },
                            onEditHero = { hero ->
                                vm.startEditing(hero)
                                navController.navigate(Routes.CHARACTER_CREATOR)
                            },
                            onDuplicateHero = vm::duplicateHero,
                            onDeleteHero = vm::deleteHero
                        )
                    }

                    composable(Routes.CHARACTER_CREATOR) {
                        CharacterCreatorScreen(
                            assetManager = vm.assetManager,
                            draft = draft,
                            hasUnsavedChanges = hasUnsaved,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUpdateDraft = vm::updateDraft,
                            onRandomize = vm::randomizeDraft,
                            onBeginStroke = vm::beginPixelStroke,
                            onApplyPixels = vm::applyPixelMap,
                            onCommitStroke = vm::commitPixelStroke,
                            onUndo = vm::undoPixelEdit,
                            onRedo = vm::redoPixelEdit,
                            onClearFacing = vm::clearFacingPixels,
                            onSave = {
                                vm.saveDraft { navController.popBackStack() }
                            },
                            onSaveAndPlay = {
                                vm.saveDraft {
                                    navController.navigate(Routes.PLAY) {
                                        popUpTo(Routes.HERO_ROSTER) { inclusive = false }
                                    }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.PLAY) {
                        GameScreen(
                            assetManager = vm.assetManager,
                            engine = vm.gameEngine,
                            hero = selectedHero,
                            onEditHero = {
                                vm.startEditing(selectedHero)
                                navController.navigate(Routes.CHARACTER_CREATOR)
                            },
                            onBackToRoster = {
                                navController.popBackStack(Routes.HERO_ROSTER, inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
