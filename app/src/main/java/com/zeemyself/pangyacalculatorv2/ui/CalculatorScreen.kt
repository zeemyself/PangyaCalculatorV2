package com.zeemyself.pangyacalculatorv2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pangya Calculator", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InputSection(
                uiState = uiState,
                onDistanceChange = viewModel::onDistanceChange,
                onHeightChange = viewModel::onHeightChange,
                onWindChange = viewModel::onWindChange,
                onAngleChange = viewModel::onAngleChange,
                onTerrainChange = viewModel::onTerrainChange,
                onSlopeChange = viewModel::onSlopeChange
            )

            Button(
                onClick = { viewModel.calculate() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Calculate", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
            }

            if (uiState.resultTomahawk != null) {
                ResultSection(uiState)
            }
        }
    }
}

@Composable
fun InputSection(
    uiState: CalculatorUiState,
    onDistanceChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWindChange: (String) -> Unit,
    onAngleChange: (String) -> Unit,
    onTerrainChange: (String) -> Unit,
    onSlopeChange: (String) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Input Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InputField(
                    value = uiState.distance,
                    onValueChange = onDistanceChange,
                    label = "Distance",
                    modifier = Modifier.weight(1f)
                )
                InputField(
                    value = uiState.height,
                    onValueChange = onHeightChange,
                    label = "Height",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InputField(
                    value = uiState.wind,
                    onValueChange = onWindChange,
                    label = "Wind",
                    modifier = Modifier.weight(1f)
                )
                InputField(
                    value = uiState.angle,
                    onValueChange = onAngleChange,
                    label = "Angle",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InputField(
                    value = uiState.terrain,
                    onValueChange = onTerrainChange,
                    label = "Terrain",
                    modifier = Modifier.weight(1f)
                )
                InputField(
                    value = uiState.slope,
                    onValueChange = onSlopeChange,
                    label = "Slope",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        singleLine = true,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultSection(uiState: CalculatorUiState) {
    var state by remember { mutableIntStateOf(0) }
    val titles = listOf("Tomahawk", "Dunk/Cobra", "Spike/BS")

    Column(modifier = Modifier.fillMaxWidth()) {
        PrimaryTabRow(selectedTabIndex = state) {
            titles.forEachIndexed { index, title ->
                Tab(
                    selected = state == index,
                    onClick = { state = index },
                    text = { Text(title) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            0 -> uiState.resultTomahawk?.let { ResultCard(it, "Tomahawk") }
            1 -> uiState.resultDunk?.let { ResultCard(it, "Dunk / Cobra") }
            2 -> uiState.resultSpike?.let { ResultCard(it, "Spike / Backspin") }
        }
    }
}

@Composable
fun ResultCard(result: CalculationResult, title: String) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                // Front / Forward
                Column(modifier = Modifier.weight(1f)) {
                    Text("Front / Forward", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ResultRow("Result", result.resultFront)
                    ResultRow("Percent", result.percentFront)
                    ResultRow("Force", result.forceFront)
                    if (result.spinFront.isNotEmpty()) {
                        ResultRow("Spin", result.spinFront)
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Back / Backward
                Column(modifier = Modifier.weight(1f)) {
                    Text("Back / Backward", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ResultRow("Result", result.resultBack)
                    ResultRow("Percent", result.percentBack)
                    ResultRow("Force", result.forceBack)
                    if (result.spinBack.isNotEmpty()) {
                        ResultRow("Spin", result.spinBack)
                    }
                }
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
