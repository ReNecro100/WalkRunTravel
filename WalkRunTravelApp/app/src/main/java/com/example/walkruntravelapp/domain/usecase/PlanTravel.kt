package com.example.walkruntravelapp.domain.usecase
import androidx.compose.ui.graphics.vector.EmptyPath
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo;
import javax.inject.Inject

class PlanTravel @Inject constructor(
    private val aiResponseRepo: AIResponseRepo
) { //
    suspend operator fun invoke(travelRoute: RouteModel) : String{
        if (travelRoute.path===null || travelRoute.path?.size==0){
            return "Error: No path"
        }
        var aiResponses = aiResponseRepo.getResponse("Расскажи, что можно посмотреть в населённом пункте по координатам ${travelRoute.path?.last().toString()}")
        return aiResponses.message;
    }
}