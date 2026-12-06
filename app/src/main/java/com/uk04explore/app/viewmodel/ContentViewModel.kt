package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uk04explore.app.data.local.NotificationPrefs
import com.uk04explore.app.data.remote.dto.AppNotification
import com.uk04explore.app.data.remote.dto.GalleryItem
import com.uk04explore.app.data.remote.dto.SiteContent
import com.uk04explore.app.data.repository.ContentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Website-managed content: hero slides, stats, founders, gallery and the notification feed. */
class ContentViewModel(
    private val repository: ContentRepository,
    private val prefs: NotificationPrefs,
) : ViewModel() {

    private val _site = MutableStateFlow<UiState<SiteContent>>(UiState.Idle)
    val site: StateFlow<UiState<SiteContent>> = _site.asStateFlow()

    private val _gallery = MutableStateFlow<UiState<List<GalleryItem>>>(UiState.Idle)
    val gallery: StateFlow<UiState<List<GalleryItem>>> = _gallery.asStateFlow()

    private val _notifications = MutableStateFlow<UiState<List<AppNotification>>>(UiState.Idle)
    val notifications: StateFlow<UiState<List<AppNotification>>> = _notifications.asStateFlow()

    private val _unread = MutableStateFlow(0)
    val unread: StateFlow<Int> = _unread.asStateFlow()

    init {
        loadSite()
        loadGallery()
        loadNotifications()
    }

    /** Retries a few times because the free Render instance may still be waking up. */
    private suspend fun <T> withRetry(block: suspend () -> T): T {
        var last: Exception? = null
        repeat(3) { attempt ->
            try {
                return block()
            } catch (e: Exception) {
                last = e
                delay(2500L * (attempt + 1))
            }
        }
        throw last ?: IllegalStateException("Request failed")
    }

    private fun <T> load(target: MutableStateFlow<UiState<T>>, call: suspend () -> T, onLoaded: (T) -> Unit = {}) {
        if (target.value !is UiState.Success) target.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = withRetry(call)
                target.value = UiState.Success(data)
                onLoaded(data)
            } catch (e: Exception) {
                if (target.value !is UiState.Success) target.value = UiState.Error(e.toUserMessage())
            }
        }
    }

    fun loadSite() = load(_site, { repository.site() })
    fun loadGallery() = load(_gallery, { repository.gallery() })
    fun loadNotifications() = load(_notifications, { repository.notifications() }) { list -> recomputeUnread(list) }

    fun refreshAll() {
        loadSite()
        loadGallery()
        loadNotifications()
    }

    private fun recomputeUnread(list: List<AppNotification>) {
        val seen = prefs.lastSeenIso
        _unread.value = if (seen == null) list.size else list.count { (it.createdAt ?: "") > seen }
    }

    /** Called when the notifications screen opens. ISO-8601 strings compare correctly as text. */
    fun markAllSeen() {
        val list = (_notifications.value as? UiState.Success)?.data ?: return
        list.firstOrNull()?.createdAt?.let { prefs.lastSeenIso = it }
        _unread.value = 0
    }
}
