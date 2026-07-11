package com.example.bloodglucoselogbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloodglucoselogbook.domain.model.BloodGlucoseInfo
import com.example.bloodglucoselogbook.domain.repository.BloodGlucoseRepository
import com.example.bloodglucoselogbook.utils.UnitType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class BloodGlucoseViewModel(private val bgRepository: BloodGlucoseRepository) : ViewModel() {
    // Input value entered by user
    private val _inputBgValue = MutableStateFlow("")
    var inputBgValue: StateFlow<String> = _inputBgValue.asStateFlow()

    // Current selected unit of measure
    private val _unitOfMeasure = MutableStateFlow(UnitType.MGDL)
    val unitOfMeasure: StateFlow<UnitType> = _unitOfMeasure.asStateFlow()

    // Saved BG values from DB
    private val _bgValues = MutableStateFlow<List<BloodGlucoseInfo>>(emptyList())
    val bgValues: StateFlow<List<BloodGlucoseInfo>> = _bgValues.asStateFlow()

    private val _average = MutableStateFlow(0.0)
    val average = _average.asStateFlow()

    init {
        bgRepository.getAll()
            .onEach { list ->
                _bgValues.value = list
                _average.value = calculateAverage()
            }
            .launchIn(viewModelScope)
    }

    fun updateInput(value: String) {
        if (value.matches(Regex("\\d*\\.?\\d*"))) {
            _inputBgValue.value = value
        }
    }

    fun changeUnit(newUnit: UnitType) {
        val currentValue = _inputBgValue.value.toDoubleOrNull()

        if (currentValue != null) {
            val converted = when {
                _unitOfMeasure.value == UnitType.MGDL && newUnit == UnitType.MMOL ->
                    currentValue / BG_CONVERSION_UNIT

                _unitOfMeasure.value == UnitType.MMOL && newUnit == UnitType.MGDL ->
                    currentValue * BG_CONVERSION_UNIT

                else -> currentValue
            }
            _inputBgValue.value = "%.2f".format(converted)
        }
        _unitOfMeasure.value = newUnit
    }

    fun save() {
        val number = _inputBgValue.value.toDoubleOrNull() ?: return
        if (number < 0) return

        val bgValue = if (_unitOfMeasure.value == UnitType.MGDL)
            number
        else
            number * BG_CONVERSION_UNIT

        viewModelScope.launch {
            bgRepository.insert(BloodGlucoseInfo(valueMg = bgValue))
            _inputBgValue.value = ""
        }
        _average.value = calculateAverage()
    }

    private fun calculateAverage(): Double {
        val valuesList = _bgValues.value
        if (valuesList.isEmpty()) {
            return 0.0
        }
        return valuesList.map { it.valueMg }.average()
    }

    fun formatValue(value: Double, unit: UnitType): String {
        return if (unit == UnitType.MGDL)
            "%.2f mg/dL".format(value)
        else
            "%.2f mmol/L".format(value / BG_CONVERSION_UNIT)
    }

    companion object {
        const val BG_CONVERSION_UNIT = 18.0182
    }
}