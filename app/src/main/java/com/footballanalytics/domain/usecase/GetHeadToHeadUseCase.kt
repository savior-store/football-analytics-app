package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.HeadToHeadData
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class GetHeadToHeadUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(matchId: Int): Result<HeadToHeadData> = repository.getHeadToHead(matchId)
}