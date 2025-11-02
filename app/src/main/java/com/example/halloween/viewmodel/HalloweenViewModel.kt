package com.example.halloween.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.halloween.models.House
import com.example.halloween.models.Candy
import com.example.halloween.repository.HalloweenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HalloweenUiState(
    val houses: List<House> = emptyList(),
    val totalCandies: Int = 0,
    val mostGenerousHouses: List<Pair<House, Int>> = emptyList(),
    val selectedHouse: House? = null,
    val isLoading: Boolean = false
)

class HalloweenViewModel(private val repository: HalloweenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HalloweenUiState())
    val uiState: StateFlow<HalloweenUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val houses = repository.getAllHouses()
            val totalCandies = repository.getTotalCandies()
            val mostGenerous = repository.getMostGenerousHouses()

            _uiState.value = HalloweenUiState(
                houses = houses,
                totalCandies = totalCandies,
                mostGenerousHouses = mostGenerous,
                isLoading = false
            )
        }
    }

    fun addHouse(name: String, address: String, scareLevel: Int) {
        viewModelScope.launch {
            val house = House(
                name = name,
                address = address,
                scareLevel = scareLevel,
                visitedAt = System.currentTimeMillis()
            )
            repository.insertHouse(house)
            loadData()
        }
    }

    fun updateHouse(house: House) {
        viewModelScope.launch {
            repository.updateHouse(house)
            loadData()
        }
    }

    fun deleteHouse(houseId: Long) {
        viewModelScope.launch {
            repository.deleteHouse(houseId)
            loadData()
        }
    }

    fun addCandy(houseId: Long, type: String, qty: Int) {
        viewModelScope.launch {
            val candy = Candy(
                houseId = houseId,
                type = type,
                qty = qty
            )
            repository.insertCandy(candy)
            loadData()
        }
    }

    fun updateCandy(candy: Candy) {
        viewModelScope.launch {
            repository.updateCandy(candy)
            loadData()
        }
    }

    fun deleteCandy(candyId: Long) {
        viewModelScope.launch {
            repository.deleteCandy(candyId)
            loadData()
        }
    }

    fun selectHouse(house: House?) {
        _uiState.value = _uiState.value.copy(selectedHouse = house)
    }
}