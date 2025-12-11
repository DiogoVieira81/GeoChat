package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.repository.FirebaseDirectMessageRepository

/**
 * ViewModel para gerenciar a tela de chat direto usando LiveData (conforme pedido pelo professor).
 * Usa Firebase Firestore para sincronização em tempo real e Room para cache local.
 */
class DirectChatViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "DirectChatViewModel"
    }

    private val firebaseRepository: FirebaseDirectMessageRepository

    // LiveData para as mensagens (observável pela UI)
    private val _messages = MutableLiveData<List<DirectMessage>>(emptyList())
    val messages: LiveData<List<DirectMessage>> = _messages

    // LiveData para loading (mostrar indicador de envio)
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData para erro (mostrar mensagens de erro)
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Referência ao LiveData do Firebase (para observar)
    private var firebaseMessagesLiveData: LiveData<List<DirectMessage>>? = null

    init {
        // Inicializar repositório Firebase
        val db = AppDatabase.getDatabase(application)
        val firestore = FirebaseFirestore.getInstance()
        firebaseRepository = FirebaseDirectMessageRepository(firestore, db.getDirectMessageDao())

        Log.d(TAG, "✅ DirectChatViewModel inicializado")
    }

    /**
     * Começa a observar mensagens em tempo real do Firebase.
     * Retorna LiveData que a UI pode observar.
     *
     * @param userId1 ID do utilizador atual
     * @param userId2 ID do contacto
     * @return LiveData com lista de mensagens
     */
    fun getConversation(userId1: String, userId2: String): LiveData<List<DirectMessage>> {
        Log.d(TAG, "🔄 A iniciar observação de mensagens: $userId1 ↔ $userId2")

        // Se já existe um LiveData ativo, retornar esse
        if (firebaseMessagesLiveData == null) {
            firebaseMessagesLiveData = firebaseRepository.observeMessages(userId1, userId2)
        }

        return firebaseMessagesLiveData!!
    }

    /**
     * Envia uma mensagem para o Firebase e guarda localmente.
     *
     * @param message Mensagem a enviar
     */
    fun sendMessage(message: DirectMessage) {
        Log.d(TAG, "📤 A enviar mensagem: ${message.text.take(20)}...")

        viewModelScope.launch {
            // Mostrar loading
            _isLoading.value = true
            _errorMessage.value = null

            // Enviar para Firebase
            val result = firebaseRepository.sendMessage(message)

            // Esconder loading
            _isLoading.value = false

            // Verificar resultado
            if (result.isSuccess) {
                Log.d(TAG, "✅ Mensagem enviada com sucesso!")
            } else {
                val error = result.exceptionOrNull()
                Log.e(TAG, "❌ Erro ao enviar mensagem", error)
                _errorMessage.value = "Erro ao enviar: ${error?.message ?: "Desconhecido"}"
            }
        }
    }

    /**
     * Marca uma mensagem como lida.
     */
    fun markMessageAsRead(userId1: String, userId2: String, messageId: String) {
        viewModelScope.launch {
            firebaseRepository.markAsRead(userId1, userId2, messageId)
        }
    }

    /**
     * Apaga uma mensagem (localmente e no Firebase).
     */
    fun deleteMessage(userId1: String, userId2: String, messageId: String) {
        Log.d(TAG, "🗑️ A apagar mensagem: $messageId")

        viewModelScope.launch {
            _isLoading.value = true

            val result = firebaseRepository.deleteMessage(userId1, userId2, messageId)

            _isLoading.value = false

            if (result.isSuccess) {
                Log.d(TAG, "✅ Mensagem apagada com sucesso")
            } else {
                Log.e(TAG, "❌ Erro ao apagar mensagem", result.exceptionOrNull())
                _errorMessage.value = "Erro ao apagar mensagem"
            }
        }
    }

    /**
     * Limpa mensagem de erro.
     */
    fun clearError() {
        _errorMessage.value = null
    }

    /**
     * Remove listeners quando o ViewModel é destruído (evita memory leaks).
     */
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "🧹 DirectChatViewModel destruído, limpando listeners")
        // O listener será removido automaticamente quando o LiveData não tiver observadores
    }
}