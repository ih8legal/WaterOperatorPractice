package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Place

/** Asks where the test is taken, then says how well the app fits there. */
@Composable
fun PlacesScreen(model: StudyModel) {
    var choosing by rememberSaveable { mutableStateOf(model.place == null) }
    val place = model.place
    if (choosing || place == null) {
        Choose(model) { choosing = false }
    } else {
        Page(if (place.canadian) "Your province" else "Your state", model::back, top = place, bottom = { BigButton("Done", model::back) }) {
            Fit(place)
            TextButton({ choosing = true }) { Text("Choose another place") }
        }
    }
}

@Composable
private fun Choose(model: StudyModel, onChosen: () -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    val elsewhere = {
        model.setPlace("")
        model.back()
    }
    Page("Where will you take the test?", if (model.saved.state == null) elsewhere else model::back) {
        Text("This sets the names of the exams and adds state rules where the app has them. You can change it later.")
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), label = { Text("Search") }, singleLine = true)
        listOf("United States" to Place.states, "Canada" to Place.provinces).forEach { (country, places) ->
            val found = places.filter { it.name.contains(search.trim(), ignoreCase = true) }
            if (found.isNotEmpty()) {
                Text(country, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                Panel {
                    found.forEachIndexed { i, place ->
                        if (i > 0) HorizontalDivider()
                        Line(place.name, place.summary) {
                            model.setPlace(place.code)
                            onChosen()
                        }
                    }
                }
            }
        }
        Panel { Line("Somewhere else, or not sure", "Uses the 2025 national outlines", elsewhere) }
    }
}

@Composable
private fun Fit(place: Place) {
    val open = opener()
    Text(place.name, style = MaterialTheme.typography.headlineMedium)
    Panel {
        Text(place.summary, style = MaterialTheme.typography.titleMedium)
        Text(place.explanation)
        place.note?.let { Text(it, modifier = Modifier.padding(top = 4.dp)) }
        TextButton({ open(place.url) }) { Text(if (place.url == Place.EVERY_STATE) "Every state's program (EPA)" else "${place.name}'s official page") }
    }
    Text(
        "As of January 2027. Exams change, so check with your certification office before you register.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
