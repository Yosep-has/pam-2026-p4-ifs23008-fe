package org.delcom.pam_p4_ifs23008.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigData
import org.delcom.pam_p4_ifs23008.network.plants.service.IPigRepository
import javax.inject.Inject

sealed interface PigsUIState {
    data class Success(val data: List<ResponsePigData>) : PigsUIState
    data class Error(val message: String) : PigsUIState
    object Loading : PigsUIState
}

sealed interface PigUIState {
    data class Success(val data: ResponsePigData) : PigUIState
    data class Error(val message: String) : PigUIState
    object Loading : PigUIState
}

sealed interface PigActionUIState {
    data class Success(val message: String) : PigActionUIState
    data class Error(val message: String) : PigActionUIState
    object Loading : PigActionUIState
}

data class UIStatePig(
    val pigs: PigsUIState = PigsUIState.Loading,
    var pig: PigUIState = PigUIState.Loading,
    var pigAction: PigActionUIState = PigActionUIState.Loading
)

@HiltViewModel
@Keep
class PigViewModel @Inject constructor(
    private val repository: IPigRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStatePig())
    val uiState = _uiState.asStateFlow()

    fun getAllPigs(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(pigs = PigsUIState.Loading) }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.getAllPigs(search)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            PigsUIState.Success(it.data!!.pigs)
                        } else {
                            PigsUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        PigsUIState.Error(it.message ?: "Unknown error")
                    }
                )
                it.copy(pigs = tmpState)
            }
        }
    }

    fun postPig(
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(pigAction = PigActionUIState.Loading) }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.postPig(
                        nama = nama,
                        asalPerkembangan = asalPerkembangan,
                        ciriCiri = ciriCiri,
                        keunggulan = keunggulan,
                        file = file
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            PigActionUIState.Success(it.data!!.pigId)
                        } else {
                            PigActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        PigActionUIState.Error(it.message ?: "Unknown error")
                    }
                )
                it.copy(pigAction = tmpState)
            }
        }
    }

    fun getPigById(pigId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(pig = PigUIState.Loading) }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.getPigById(pigId)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            PigUIState.Success(it.data!!.pig)
                        } else {
                            PigUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        PigUIState.Error(it.message ?: "Unknown error")
                    }
                )
                it.copy(pig = tmpState)
            }
        }
    }

    fun putPig(
        pigId: String,
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(pigAction = PigActionUIState.Loading) }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.putPig(
                        pigId = pigId,
                        nama = nama,
                        asalPerkembangan = asalPerkembangan,
                        ciriCiri = ciriCiri,
                        keunggulan = keunggulan,
                        file = file
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            PigActionUIState.Success(it.message)
                        } else {
                            PigActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        PigActionUIState.Error(it.message ?: "Unknown error")
                    }
                )
                it.copy(pigAction = tmpState)
            }
        }
    }

    fun deletePig(pigId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(pigAction = PigActionUIState.Loading) }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.deletePig(pigId)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            PigActionUIState.Success(it.message)
                        } else {
                            PigActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        PigActionUIState.Error(it.message ?: "Unknown error")
                    }
                )
                it.copy(pigAction = tmpState)
            }
        }
    }
}

