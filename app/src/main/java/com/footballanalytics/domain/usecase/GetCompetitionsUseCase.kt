package com.footballanalytics.domain.usecase

import com.footballanalytics.domain.model.Competition
import com.footballanalytics.domain.repository.MatchRepository
import javax.inject.Inject
import com.footballanalytics.domain.model.Result

class GetCompetitionsUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(): Result<List<Competition>> = repository.getCompetitions()
}