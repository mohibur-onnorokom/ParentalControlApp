package tech.utkorsho.parentalcontrol.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import tech.utkorsho.parentalcontrol.grpc.ControlClient
import tech.utkorsho.parentalcontrol.message.AppControlCommand

class CommandViewModel : ViewModel() {

    private val client = ControlClient(host = "10.0.2.2", port = 9090) // ✅ Emulator → PC
    private val _commands = MutableStateFlow<List<AppControlCommand>>(emptyList())
    val commands: StateFlow<List<AppControlCommand>> = _commands.asStateFlow()

    init {
        client.subscribe(childId = "child123")
        viewModelScope.launch {
            client.commands.collect { cmd ->
                _commands.update { it + cmd }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        client.shutdown()
    }
}
