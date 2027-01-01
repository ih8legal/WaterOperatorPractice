package io.github.ih8legal.waterprep.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import io.github.ih8legal.waterprep.Screen
import io.github.ih8legal.waterprep.StudyModel

@Composable
fun App(model: StudyModel) {
    BackHandler(enabled = model.screen != Screen.Home, onBack = model::back)
    when (model.screen) {
        Screen.Home -> HomeScreen(model)
        Screen.Study -> StudyScreen(model)
        Screen.Exam -> ExamScreen(model)
        Screen.ExamResult -> ExamResultScreen(model)
        Screen.Cards -> CardsScreen(model)
        Screen.Flagged -> FlaggedScreen(model)
        Screen.Links -> LinksScreen(model)
        Screen.About -> AboutScreen(model)
        Screen.Places -> PlacesScreen(model)
        Screen.Certs -> CertsScreen(model)
    }
}
