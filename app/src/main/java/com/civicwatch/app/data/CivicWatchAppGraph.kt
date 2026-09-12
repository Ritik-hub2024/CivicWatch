package com.civicwatch.app.data

import com.civicwatch.app.data.ai.AiRepository
import com.civicwatch.app.data.ai.CivicAiRepositoryImpl
import com.civicwatch.app.data.ai.LocalCivicAiEngine
import com.civicwatch.app.data.auth.AuthRepository
import com.civicwatch.app.data.auth.DemoAuthRepository
import com.civicwatch.app.data.complaints.ComplaintRepository
import com.civicwatch.app.data.complaints.HybridComplaintRepository

/** Simple app-lifetime graph; remote implementations can replace these interfaces later. */
object CivicWatchAppGraph {
    val authRepository: AuthRepository = DemoAuthRepository()
    val aiRepository: AiRepository = CivicAiRepositoryImpl(LocalCivicAiEngine())
    val complaintRepository: ComplaintRepository = HybridComplaintRepository()
}
