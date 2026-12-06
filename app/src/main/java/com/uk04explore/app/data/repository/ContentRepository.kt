package com.uk04explore.app.data.repository

import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.dto.AppNotification
import com.uk04explore.app.data.remote.dto.GalleryItem
import com.uk04explore.app.data.remote.dto.SiteContent

/** Admin-managed marketing content shared with the website: hero slides, founders, gallery, notifications. */
class ContentRepository(private val api: ApiService) {
    suspend fun site(): SiteContent = api.getSite().data
    suspend fun gallery(): List<GalleryItem> = api.getGallery(200).data
    suspend fun notifications(since: String? = null): List<AppNotification> = api.getNotifications(since, 30).data
}
