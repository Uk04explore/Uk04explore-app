package com.uk04explore.app.data.repository

import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.dto.ContactRequestBody
import com.uk04explore.app.data.remote.dto.PlanTripRequestBody

class LeadRepository(private val api: ApiService) {
    suspend fun submitPlanTrip(body: PlanTripRequestBody) = api.submitPlanTrip(body)
    suspend fun submitContact(body: ContactRequestBody) = api.submitContact(body)
}
