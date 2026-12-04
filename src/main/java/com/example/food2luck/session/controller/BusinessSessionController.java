package com.example.food2luck.session.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.session.dto.BusinessStartRequest;
import com.example.food2luck.session.dto.BusinessStartResponse;
import com.example.food2luck.session.service.BusinessSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/business")
public class BusinessSessionController {

    private final BusinessSessionService businessSessionService;

    public BusinessSessionController(BusinessSessionService businessSessionService) {
        this.businessSessionService = businessSessionService;
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessStartResponse start(@RequestBody BusinessStartRequest request, Authentication authentication) {
        var session = businessSessionService.startBusiness(CurrentUser.id(authentication), request);
        return new BusinessStartResponse(
                session.sessionId,
                new BusinessStartResponse.Notification("BUSINESS_START", "트럭이 영업을 시작했어요!")
        );
    }

    @PostMapping("/end")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void end(Authentication authentication) {
        businessSessionService.endBusiness(CurrentUser.id(authentication));
    }

    /** The owner's truck and whether it is open right now. */
    @GetMapping("/current")
    public Map<String, Object> current(Authentication authentication) {
        return businessSessionService.current(CurrentUser.id(authentication));
    }
}
