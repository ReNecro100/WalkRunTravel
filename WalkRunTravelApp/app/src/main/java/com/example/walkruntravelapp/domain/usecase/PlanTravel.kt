package com.example.walkruntravelapp.domain.usecase
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo;

class PlanTravel() {
    suspend operator fun invoke(distance: Int?, time: Int?, routeRepo: RouteRepo, aiResponseRepo: AIResponseRepo) : String{
        var travelRoute = routeRepo.generateRoute(3, distance, time);
        var aiResponses = aiResponseRepo.getResponse("Расскажи, что можно посмотреть в населённом пункте по координатам ${travelRoute.path.last().toString()}")
        return aiResponses.message;
    }
}