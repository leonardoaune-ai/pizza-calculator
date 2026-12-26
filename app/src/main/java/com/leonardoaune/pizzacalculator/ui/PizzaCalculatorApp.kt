package com.leonardoaune.pizzacalculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leonardoaune.pizzacalculator.CalculationUiState
import com.leonardoaune.pizzacalculator.CalculatorUiState
import com.leonardoaune.pizzacalculator.CalculatorViewModel
import com.leonardoaune.pizzacalculator.DoughBallUiState
import com.leonardoaune.pizzacalculator.DoughMethod
import com.leonardoaune.pizzacalculator.DoughResult
import com.leonardoaune.pizzacalculator.PrefermentResult
import com.leonardoaune.pizzacalculator.ui.theme.PizzaCalculatorTheme
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzaCalculatorApp(viewModel: CalculatorViewModel = viewModel()) {
    val state = viewModel.uiState
    val onStateChange: (CalculatorUiState) -> Unit = { updated ->
        viewModel.update { updated }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Pizza calculator") },
                actions = {
                    IconButton(onClick = viewModel::reset) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset calculator")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Dough for your next pizza night",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Enter your pizzas and fermentation schedule. Ingredient amounts update as you type.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PizzaSizesCard(
                state = state,
                onStateChange = onStateChange,
                onAddBall = viewModel::addBall,
                onRemoveBall = viewModel::removeBall
            )
            DoughMethodCard(
                selectedMethod = state.method,
                onMethodSelected = viewModel::selectMethod
            )
            IngredientsCard(state = state, onStateChange = onStateChange)
            FermentationCard(state = state, onStateChange = onStateChange)
            ResultCard(calculation = viewModel.calculation)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PizzaSizesCard(
    state: CalculatorUiState,
    onStateChange: (CalculatorUiState) -> Unit,
    onAddBall: () -> Unit,
    onRemoveBall: (Int) -> Unit
) {
    SectionCard(
        title = "Pizzas",
        subtitle = "Set the dough weight and quantity for each size."
    ) {
        state.balls.forEachIndexed { index, ball ->
            DoughBallEditor(
                ball = ball,
                canRemove = state.balls.size > 1,
                onChange = { updated ->
                    onStateChange(
                        state.copy(
                            balls = state.balls.map { existing ->
                                if (existing.id == ball.id) updated else existing
                            }
                        )
                    )
                },
                onRemove = { onRemoveBall(ball.id) }
            )
            if (index < state.balls.lastIndex) {
                HorizontalDivider()
            }
        }
        OutlinedButton(onClick = onAddBall, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add pizza size")
        }
    }
}

@Composable
private fun DoughBallEditor(
    ball: DoughBallUiState,
    canRemove: Boolean,
    onChange: (DoughBallUiState) -> Unit,
    onRemove: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = ball.name,
                onValueChange = { onChange(ball.copy(name = it)) },
                label = { Text("Size name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove, enabled = canRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove ${ball.displayName}"
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NumberField(
                value = ball.gramsPerPizza,
                onValueChange = { onChange(ball.copy(gramsPerPizza = it)) },
                label = "Grams per pizza",
                suffix = { Text("g") },
                modifier = Modifier.weight(1f)
            )
            NumberField(
                value = ball.count,
                onValueChange = { onChange(ball.copy(count = it)) },
                label = "Quantity",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DoughMethodCard(
    selectedMethod: DoughMethod,
    onMethodSelected: (DoughMethod) -> Unit
) {
    SectionCard(
        title = "Dough method",
        subtitle = "Choosing a method loads its hydration, leavening, and timing presets."
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MethodChip(DoughMethod.YEAST, selectedMethod, onMethodSelected, Modifier.weight(1f))
            MethodChip(DoughMethod.SOURDOUGH, selectedMethod, onMethodSelected, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MethodChip(DoughMethod.BIGA, selectedMethod, onMethodSelected, Modifier.weight(1f))
            MethodChip(DoughMethod.POOLISH, selectedMethod, onMethodSelected, Modifier.weight(1f))
        }
        Text(
            text = selectedMethod.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MethodChip(
    method: DoughMethod,
    selectedMethod: DoughMethod,
    onMethodSelected: (DoughMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = method == selectedMethod,
        onClick = { onMethodSelected(method) },
        label = { Text(method.displayName) },
        modifier = modifier
    )
}

@Composable
private fun IngredientsCard(
    state: CalculatorUiState,
    onStateChange: (CalculatorUiState) -> Unit
) {
    SectionCard(
        title = "Formula",
        subtitle = "Percentages are baker's percentages based on total flour, including preferment flour."
    ) {
        NumberField(
            value = state.hydrationPercent,
            onValueChange = { onStateChange(state.copy(hydrationPercent = it)) },
            label = "Hydration",
            suffix = { Text("%") },
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider()
        IngredientToggle(
            label = "Salt",
            checked = state.saltEnabled,
            value = state.saltPercent,
            onCheckedChange = { onStateChange(state.copy(saltEnabled = it)) },
            onValueChange = { onStateChange(state.copy(saltPercent = it)) }
        )
        IngredientToggle(
            label = "Sugar",
            checked = state.sugarEnabled,
            value = state.sugarPercent,
            onCheckedChange = { onStateChange(state.copy(sugarEnabled = it)) },
            onValueChange = { onStateChange(state.copy(sugarPercent = it)) }
        )
        IngredientToggle(
            label = "Oil",
            checked = state.oilEnabled,
            value = state.oilPercent,
            onCheckedChange = { onStateChange(state.copy(oilEnabled = it)) },
            onValueChange = { onStateChange(state.copy(oilPercent = it)) }
        )
        HorizontalDivider()
        if (state.method == DoughMethod.SOURDOUGH) {
            NumberField(
                value = state.starterPercent,
                onValueChange = { onStateChange(state.copy(starterPercent = it)) },
                label = "Active starter",
                suffix = { Text("%") },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Starter is calculated at 100% hydration. Its flour and water are included in the formula.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            NumberField(
                value = state.yeastPercent,
                onValueChange = { onStateChange(state.copy(yeastPercent = it)) },
                label = "Instant yeast",
                suffix = { Text("%") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun IngredientToggle(
    label: String,
    checked: Boolean,
    value: String,
    onCheckedChange: (Boolean) -> Unit,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
        if (checked) {
            NumberField(
                value = value,
                onValueChange = onValueChange,
                label = "$label percentage",
                suffix = { Text("%") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FermentationCard(
    state: CalculatorUiState,
    onStateChange: (CalculatorUiState) -> Unit
) {
    SectionCard(
        title = "Fermentation",
        subtitle = "Plan each stage and see the total time in the recipe."
    ) {
        if (state.method == DoughMethod.BIGA || state.method == DoughMethod.POOLISH) {
            NumberField(
                value = state.prefermentHours,
                onValueChange = { onStateChange(state.copy(prefermentHours = it)) },
                label = "Preferment time",
                suffix = { Text("hours") },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = if (state.method == DoughMethod.SOURDOUGH) {
                    "Use an active, ready-to-use starter. Bulk fermentation and proofing are timed below."
                } else {
                    "This straight dough has no separate preferment stage."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        NumberField(
            value = state.bulkHours,
            onValueChange = { onStateChange(state.copy(bulkHours = it)) },
            label = "Bulk fermentation",
            suffix = { Text("hours") },
            modifier = Modifier.fillMaxWidth()
        )
        NumberField(
            value = state.proofHours,
            onValueChange = { onStateChange(state.copy(proofHours = it)) },
            label = "Final proof",
            suffix = { Text("hours") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Use decimal hours when needed: 1.5 means 1 hour 30 minutes.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ResultCard(calculation: CalculationUiState) {
    when (calculation) {
        is CalculationUiState.Error -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Check your inputs",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = calculation.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        is CalculationUiState.Success -> RecipeResult(calculation.result)
    }
}

@Composable
private fun RecipeResult(result: DoughResult) {
    val preferment = result.preferment
    SectionCard(
        title = "Your recipe",
        subtitle = "${result.pizzaCount} ${if (result.pizzaCount == 1) "pizza" else "pizzas"}"
    ) {
        Text(
            text = formatGrams(result.totalDoughGrams),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Total dough",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider()
        Text("Total formula", style = MaterialTheme.typography.titleMedium)
        GramRow(if (preferment == null) "Flour" else "Flour (including preferment)", result.flourGrams)
        GramRow(if (preferment == null) "Water" else "Water (including preferment)", result.waterGrams)
        if (result.saltGrams > 0.0) GramRow("Salt", result.saltGrams)
        if (result.sugarGrams > 0.0) GramRow("Sugar", result.sugarGrams)
        if (result.oilGrams > 0.0) GramRow("Oil", result.oilGrams)
        if (result.yeastGrams > 0.0) GramRow("Instant yeast", result.yeastGrams)

        if (preferment != null) {
            HorizontalDivider()
            PrefermentSection(preferment = preferment, starterGrams = result.starterGrams)
            HorizontalDivider()
            Text("Final mix", style = MaterialTheme.typography.titleMedium)
            GramRow("Remaining flour", result.finalFlourGrams)
            GramRow("Remaining water", result.finalWaterGrams)
            if (result.finalYeastGrams > 0.0) GramRow("Remaining yeast", result.finalYeastGrams)
            if (result.saltGrams > 0.0) GramRow("Salt", result.saltGrams)
            if (result.sugarGrams > 0.0) GramRow("Sugar", result.sugarGrams)
            if (result.oilGrams > 0.0) GramRow("Oil", result.oilGrams)
        }

        HorizontalDivider()
        Text("Fermentation schedule", style = MaterialTheme.typography.titleMedium)
        if (result.fermentation.prefermentHours > 0.0) {
            TimeRow("Preferment", result.fermentation.prefermentHours)
        }
        TimeRow("Bulk fermentation", result.fermentation.bulkHours)
        TimeRow("Final proof", result.fermentation.proofHours)
        HorizontalDivider()
        TimeRow("Total time", result.fermentation.totalHours, emphasized = true)
    }
}

@Composable
private fun PrefermentSection(preferment: PrefermentResult, starterGrams: Double) {
    Text(preferment.name, style = MaterialTheme.typography.titleMedium)
    if (starterGrams > 0.0) {
        GramRow("Active starter", starterGrams)
        Text(
            text = "Contains ${formatGrams(preferment.flourGrams)} flour and ${formatGrams(preferment.waterGrams)} water.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        GramRow("Flour", preferment.flourGrams)
        GramRow("Water", preferment.waterGrams)
        if (preferment.yeastGrams > 0.0) GramRow("Yeast", preferment.yeastGrams)
    }
    Text(
        text = "Preferment flour and water are already included in the total formula above.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    suffix: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Decimal
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        suffix = suffix,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
    )
}

@Composable
private fun GramRow(label: String, grams: Double) {
    ResultRow(label = label, value = formatGrams(grams))
}

@Composable
private fun TimeRow(label: String, hours: Double, emphasized: Boolean = false) {
    ResultRow(label = label, value = formatHours(hours), emphasized = emphasized)
}

@Composable
private fun ResultRow(label: String, value: String, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatGrams(grams: Double): String =
    String.format(Locale.getDefault(), "%.1f g", grams)

private fun formatHours(hours: Double): String {
    val totalMinutes = (hours * 60).roundToInt()
    val wholeHours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        wholeHours == 0 -> "$minutes min"
        minutes == 0 -> "$wholeHours h"
        else -> "$wholeHours h $minutes min"
    }
}

@Preview(showBackground = true)
@Composable
private fun PizzaCalculatorAppPreview() {
    PizzaCalculatorTheme {
        PizzaCalculatorApp(CalculatorViewModel())
    }
}
