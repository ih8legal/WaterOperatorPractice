package io.github.ih8legal.waterprep.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.ih8legal.waterprep.R
import io.github.ih8legal.waterprep.study.Choice
import io.github.ih8legal.waterprep.study.FORMULA_SHEET
import io.github.ih8legal.waterprep.study.Formulas

/** A page with a title, contents that scroll, and buttons that stay at the bottom. Scrolls back up when [top] changes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Page(
    title: String,
    onBack: (() -> Unit)?,
    top: Any? = null,
    actions: @Composable () -> Unit = {},
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (onBack != null) IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), "Back") }
                },
                actions = { actions() },
            )
        },
        bottomBar = {
            if (bottom != null) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp, 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = bottom,
                )
            }
        },
    ) { inner ->
        val scroll = rememberScrollState()
        LaunchedEffect(top) { scroll.scrollTo(0) }
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(scroll).padding(16.dp, 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }
}

@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, modifier.widthIn(max = 640.dp).fillMaxWidth().heightIn(min = 52.dp), enabled = enabled) { Text(text) }
}

@Composable
fun Panel(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surfaceContainer, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

/** One choice. Once [revealed], it says whether it's right and why. */
@Composable
fun ChoiceCard(choice: Choice, picked: Boolean, revealed: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val (container, text) =
        when {
            revealed && choice.right -> rightContainer() to onRightContainer()
            revealed && picked -> colors.errorContainer to colors.onErrorContainer
            picked -> colors.primaryContainer to colors.onPrimaryContainer
            else -> colors.surface to colors.onSurface
        }
    val state = if (!revealed) "" else if (choice.right) "Right answer. " else if (picked) "Your answer, wrong. " else ""
    OutlinedCard(
        onClick = onClick,
        enabled = !revealed,
        modifier = Modifier.fillMaxWidth().semantics { if (state.isNotEmpty()) contentDescription = state + choice.text },
        colors =
            CardDefaults.outlinedCardColors(
                containerColor = container,
                contentColor = text,
                disabledContainerColor = container,
                disabledContentColor = text,
            ),
        border = BorderStroke(if (picked) 2.dp else 1.dp, if (picked) colors.primary else colors.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp, 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (state.isNotEmpty()) Text(if (choice.right) "Right answer" else "Your answer", style = MaterialTheme.typography.labelMedium)
            Text(choice.text, style = MaterialTheme.typography.bodyLarge)
            if (revealed) Text(choice.why, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Opens web pages, if there is a browser on this phone. */
@Composable
fun opener(): (String) -> Unit {
    val browser = LocalUriHandler.current
    return { url ->
        try {
            browser.openUri(url)
        } catch (_: IllegalArgumentException) {
            // There is none.
        }
    }
}

/** A button that shows the formulas, as on the sheet that comes with the exam. */
@Composable
fun FormulasButton() {
    var shown by rememberSaveable { mutableStateOf(false) }
    TextButton({ shown = true }) { Text("Formulas") }
    if (!shown) return
    val open = opener()
    AlertDialog(
        onDismissRequest = { shown = false },
        title = { Text("Formulas") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Formulas.groups.forEach { group ->
                    Text(group.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    group.lines.forEach { Text(it) }
                }
            }
        },
        confirmButton = { TextButton({ shown = false }) { Text("Close") } },
        dismissButton = { TextButton({ open(FORMULA_SHEET) }) { Text("Official sheet") } },
    )
}
