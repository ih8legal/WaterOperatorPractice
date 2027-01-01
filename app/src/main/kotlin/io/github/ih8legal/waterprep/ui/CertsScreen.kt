package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.StudyModel
import io.github.ih8legal.waterprep.study.Cert
import io.github.ih8legal.waterprep.study.Kind

/** Asks which exam to study for. */
@Composable
fun CertsScreen(model: StudyModel) {
    Page("Which exam?", model::back, bottom = { BigButton("Done", model::back) }) {
        Text("If you're in training, choose the level you're training for. Higher levels also ask what the lower ones do. You can change this later, and what you've learned is kept.")
        listOf(
            "Water distribution" to listOf(Kind.Distribution, Kind.Small),
            "Water treatment" to listOf(Kind.Treatment),
            "Backflow and cross-connections" to listOf(Kind.Specialist, Kind.Tester),
        ).forEach { (title, kinds) ->
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Panel(Modifier.selectableGroup()) {
                Cert.entries.filter { it.kind in kinds }.forEach { CertRow(model, it) }
            }
        }
        Text(
            "The specialist exam is Washington's own, so its questions follow that state's rules. " +
                "No official split was found for the specialist and tester exams, so their mock exams are shorter and the split is a guess.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CertRow(model: StudyModel, cert: Cert) {
    val chosen = model.cert == cert
    Row(
        Modifier.fillMaxWidth().selectable(chosen, role = Role.RadioButton) { model.setCert(cert) }.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(chosen, onClick = null)
        Column {
            Text(cert.fullName(model.place), style = MaterialTheme.typography.bodyLarge)
            Text("${cert.about}. ${model.sizeOf(cert)} questions", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
