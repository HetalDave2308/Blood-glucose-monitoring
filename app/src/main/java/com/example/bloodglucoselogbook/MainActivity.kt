package com.example.bloodglucoselogbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bloodglucoselogbook.data.BloodGlucoseDatabase
import com.example.bloodglucoselogbook.data.repository.BloodGlucoseRepositoryImpl
import com.example.bloodglucoselogbook.ui.theme.BloodGlucoseLogBookTheme
import com.example.bloodglucoselogbook.ui.theme.SetStatusBarColor
import com.example.bloodglucoselogbook.utils.UnitType
import com.example.bloodglucoselogbook.viewmodel.BloodGlucoseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bloodGlucoseDatabase = BloodGlucoseDatabase.getInstance(applicationContext)
        val bloodGlucoseRepository = BloodGlucoseRepositoryImpl(bloodGlucoseDatabase.dao())
        val bloodGlucoseViewModel = BloodGlucoseViewModel(bloodGlucoseRepository)

        setContent {
            BloodGlucoseLogBookTheme {
                SetStatusBarColor(color = Color.White, darkIcons = true)
                BloodGlucoseScreen(bloodGlucoseViewModel)
            }
        }
    }

    @Composable
    fun BloodGlucoseScreen(bloodGlucoseViewModel: BloodGlucoseViewModel) {
        val input by bloodGlucoseViewModel.inputBgValue.collectAsState()
        val unit by bloodGlucoseViewModel.unitOfMeasure.collectAsState()
        val values by bloodGlucoseViewModel.bgValues.collectAsState()
        val average by bloodGlucoseViewModel.average.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .absolutePadding(left = 20.dp, right = 20.dp, top = 70.dp)
        ) {

            Text(text = "Your average is: ${bloodGlucoseViewModel.formatValue(average, unit)}")
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Text("Add measurement:")
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = unit == UnitType.MGDL,
                    onClick = {
                        bloodGlucoseViewModel.changeUnit(UnitType.MGDL)
                    })
                Text(UnitType.MGDL.label)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = unit == UnitType.MMOL,
                    onClick = {
                        bloodGlucoseViewModel.changeUnit(UnitType.MMOL)
                    })
                Text(UnitType.MMOL.label)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = input,
                    onValueChange = {
                        bloodGlucoseViewModel.updateInput(it)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (unit == UnitType.MGDL) UnitType.MGDL.label else UnitType.MMOL.label)
            }

            Button(
                onClick = { bloodGlucoseViewModel.save() },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Save")
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Previous Values:")
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(values) { item ->
                    Text(
                        bloodGlucoseViewModel.formatValue(item.valueMg, unit),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}