package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiConsultationResult
import com.example.data.AiStyleRepository
import com.example.data.AtelierCatalog
import com.example.data.AtelierRepository
import com.example.data.InspirationRefEntity
import com.example.data.LookbookEntryEntity
import com.example.data.StyleDnaEntity
import com.example.data.WardrobeItemEntity
import com.example.data.buildStylistBrief
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AtelierTab(val route: String, val label: String) {
    OVERVIEW("overview", "Overview"),
    DNA("dna", "Style DNA"),
    INSPIRATION("inspiration", "Inspire"),
    WARDROBE("wardrobe", "Wardrobe"),
    LOOKBOOK("lookbook", "Lookbook"),
    DIRECTOR("director", "Director")
}

sealed interface ConsultationUiState {
    data object Idle : ConsultationUiState
    data object Loading : ConsultationUiState
    data class Success(val result: AiConsultationResult) : ConsultationUiState
    data class Error(val message: String) : ConsultationUiState
}

data class AtelierUiState(
    val styleDna: StyleDnaEntity = StyleDnaEntity(),
    val inspirations: List<InspirationRefEntity> = emptyList(),
    val wardrobe: List<WardrobeItemEntity> = emptyList(),
    val lookbook: List<LookbookEntryEntity> = emptyList(),
    val currentTab: AtelierTab = AtelierTab.OVERVIEW,
    val selectedWardrobeCategory: String = "All",
    val selectedLookbookOccasion: String = "All",
    val stagedRefUris: List<Uri> = emptyList(),
    val isSavingRefs: Boolean = false,
    val directorTask: String = AtelierCatalog.directorTasks.first(),
    val directorContext: String = "",
    val directorPhotoUri: Uri? = null,
    val generatedBrief: String = "",
    val consultationState: ConsultationUiState = ConsultationUiState.Idle,
    val isLiveAiConnected: Boolean = false
)

private data class PersistentBundle(
    val dna: StyleDnaEntity,
    val refs: List<InspirationRefEntity>,
    val wardrobe: List<WardrobeItemEntity>,
    val lookbook: List<LookbookEntryEntity>
)

private data class LocalSessionState(
    val tab: AtelierTab = AtelierTab.OVERVIEW,
    val wardrobeCategory: String = "All",
    val lookbookOccasion: String = "All",
    val stagedRefUris: List<Uri> = emptyList(),
    val isSavingRefs: Boolean = false,
    val directorTask: String = AtelierCatalog.directorTasks.first(),
    val directorContext: String = "",
    val directorPhotoUri: Uri? = null,
    val generatedBrief: String = "",
    val consultationState: ConsultationUiState = ConsultationUiState.Idle
)

class AtelierViewModel(
    private val repository: AtelierRepository,
    private val aiRepository: AiStyleRepository
) : ViewModel() {

    private val sessionState = MutableStateFlow(LocalSessionState())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val persistentFlow = combine(
        repository.styleDna,
        repository.inspirations,
        repository.wardrobe,
        repository.lookbook
    ) { dna, refs, wardrobe, lookbook ->
        PersistentBundle(dna, refs, wardrobe, lookbook)
    }

    val uiState: StateFlow<AtelierUiState> = combine(
        persistentFlow,
        sessionState
    ) { data, session ->
        AtelierUiState(
            styleDna = data.dna,
            inspirations = data.refs,
            wardrobe = data.wardrobe,
            lookbook = data.lookbook,
            currentTab = session.tab,
            selectedWardrobeCategory = session.wardrobeCategory,
            selectedLookbookOccasion = session.lookbookOccasion,
            stagedRefUris = session.stagedRefUris,
            isSavingRefs = session.isSavingRefs,
            directorTask = session.directorTask,
            directorContext = session.directorContext,
            directorPhotoUri = session.directorPhotoUri,
            generatedBrief = session.generatedBrief,
            consultationState = session.consultationState,
            isLiveAiConnected = aiRepository.isLiveModelConnected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AtelierUiState(isLiveAiConnected = aiRepository.isLiveModelConnected)
    )

    private val _dnaSavedFlag = MutableStateFlow(false)
    val dnaSavedFlag: StateFlow<Boolean> = _dnaSavedFlag.asStateFlow()

    fun selectTab(tab: AtelierTab) {
        sessionState.value = sessionState.value.copy(tab = tab)
    }

    fun navigateBackToOverview() {
        if (sessionState.value.tab != AtelierTab.OVERVIEW) {
            sessionState.value = sessionState.value.copy(tab = AtelierTab.OVERVIEW)
        }
    }

    fun saveStyleDna(dna: StyleDnaEntity) {
        viewModelScope.launch {
            repository.saveStyleDna(dna)
            _dnaSavedFlag.value = true
            _messages.emit("Style DNA saved privately on this device.")
        }
    }

    fun clearDnaSavedFlag() {
        _dnaSavedFlag.value = false
    }

    fun stageInspirationUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val combined = (sessionState.value.stagedRefUris + uris).distinct()
        sessionState.value = sessionState.value.copy(stagedRefUris = combined)
    }

    fun removeStagedUri(uri: Uri) {
        sessionState.value = sessionState.value.copy(
            stagedRefUris = sessionState.value.stagedRefUris.filterNot { it == uri }
        )
    }

    fun commitStagedReferences(note: String) {
        val uris = sessionState.value.stagedRefUris
        if (uris.isEmpty()) {
            _messages.tryEmit("Choose one or more photographs first.")
            return
        }
        viewModelScope.launch {
            sessionState.value = sessionState.value.copy(isSavingRefs = true)
            val savedCount = repository.addInspirationFromUris(uris, note)
            sessionState.value = sessionState.value.copy(
                stagedRefUris = emptyList(),
                isSavingRefs = false
            )
            if (savedCount > 0) {
                _messages.emit("Saved $savedCount reference${if (savedCount == 1) "" else "s"} to Inspiration Studio.")
            } else {
                _messages.emit("Could not read selected image(s).")
            }
        }
    }

    fun removeInspiration(ref: InspirationRefEntity) {
        viewModelScope.launch {
            repository.removeInspiration(ref)
            _messages.emit("Reference removed.")
        }
    }

    fun selectWardrobeCategory(category: String) {
        sessionState.value = sessionState.value.copy(wardrobeCategory = category)
    }

    fun addWardrobeItem(name: String, category: String, colorName: String, notes: String): Boolean {
        if (name.isBlank()) {
            _messages.tryEmit("Please enter an item name.")
            return false
        }
        viewModelScope.launch {
            repository.addWardrobeItem(name, category, colorName, notes)
            _messages.emit("Added \"$name\" to Wardrobe.")
        }
        return true
    }

    fun removeWardrobeItem(item: WardrobeItemEntity) {
        viewModelScope.launch {
            repository.removeWardrobeItem(item)
            _messages.emit("Removed \"${item.name}\".")
        }
    }

    fun selectLookbookOccasion(occasion: String) {
        sessionState.value = sessionState.value.copy(lookbookOccasion = occasion)
    }

    fun addLookbookEntry(title: String, occasion: String, description: String, whyItWorks: String): Boolean {
        if (title.isBlank() || description.isBlank()) {
            _messages.tryEmit("Add both a look title and outfit description.")
            return false
        }
        viewModelScope.launch {
            repository.addLookbookEntry(title, occasion, description, whyItWorks)
            _messages.emit("Saved \"$title\" to Lookbook.")
        }
        return true
    }

    fun removeLookbookEntry(entry: LookbookEntryEntity) {
        viewModelScope.launch {
            repository.removeLookbookEntry(entry)
            _messages.emit("Deleted look.")
        }
    }

    fun updateDirectorTask(task: String) {
        sessionState.value = sessionState.value.copy(directorTask = task)
    }

    fun updateDirectorContext(context: String) {
        sessionState.value = sessionState.value.copy(directorContext = context)
    }

    fun updateDirectorPhoto(uri: Uri?) {
        sessionState.value = sessionState.value.copy(directorPhotoUri = uri)
    }

    fun updateGeneratedBrief(text: String) {
        sessionState.value = sessionState.value.copy(generatedBrief = text)
    }

    fun generateStylistBrief() {
        val current = uiState.value
        val brief = buildStylistBrief(
            dna = current.styleDna,
            wardrobe = current.wardrobe,
            inspirationCount = current.inspirations.size,
            task = current.directorTask,
            additionalContext = current.directorContext
        )
        sessionState.value = sessionState.value.copy(generatedBrief = brief)
        _messages.tryEmit("Stylist brief generated from your Style DNA.")
    }

    fun runStylistConsultation() {
        val current = uiState.value
        viewModelScope.launch {
            sessionState.value = sessionState.value.copy(consultationState = ConsultationUiState.Loading)
            try {
                val result = aiRepository.consultStylist(
                    task = current.directorTask,
                    context = current.directorContext,
                    dna = current.styleDna,
                    wardrobe = current.wardrobe,
                    inspirationCount = current.inspirations.size,
                    hasAttachedPhoto = current.directorPhotoUri != null
                )
                sessionState.value = sessionState.value.copy(
                    consultationState = ConsultationUiState.Success(result)
                )
            } catch (e: Exception) {
                sessionState.value = sessionState.value.copy(
                    consultationState = ConsultationUiState.Error(
                        e.localizedMessage ?: "Consultation failed."
                    )
                )
            }
        }
    }

    fun showToast(message: String) {
        _messages.tryEmit(message)
    }

    companion object {
        fun provideFactory(
            repository: AtelierRepository,
            aiRepository: AiStyleRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AtelierViewModel(repository, aiRepository) as T
            }
        }
    }
}
