package com.example.food2luck.session.controller;

import com.example.food2luck.session.dto.BusinessEndRequest;
import com.example.food2luck.session.dto.BusinessStartRequest;
import com.example.food2luck.session.dto.BusinessStartResponse;
import com.example.food2luck.session.service.BusinessSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/business")
public class BusinessSessionController {

    private final BusinessSessionService businessSessionService;

    public BusinessSessionController(BusinessSessionService businessSessionService) {
        this.businessSessionService = businessSessionService;
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessStartResponse start(@RequestBody BusinessStartRequest request) {

        Long mockTruckId = 1L;

        var session =
                businessSessionService.startBusiness(mockTruckId, request);

        return new BusinessStartResponse(
                session.sessionId,
                new BusinessStartResponse.Notification(
                        "BUSINESS_START",
                        "트럭이 영업을 시작했어요!"
                )
        );
    }

    @PostMapping("/end")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void end(@RequestBody BusinessEndRequest request) {
        businessSessionService.endBusiness(request.sessionId);
    }
}
