package com.example.food2luck.option.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.food2luck.option.dto.OptionGroupCreateRequest;
import com.example.food2luck.option.dto.OptionGroupCreateResponse;
import com.example.food2luck.option.service.OptionService;

@RestController
@RequestMapping("/menus")
public class OptionController {

    private final OptionService optionService;

    public OptionController(OptionService optionService) {
        this.optionService = optionService;
    }

    @PostMapping("/{menuId}/options")
    @ResponseStatus(HttpStatus.CREATED)
    public OptionGroupCreateResponse createOptionGroup(
            @PathVariable("menuId") Long menuId,
            @RequestBody OptionGroupCreateRequest req
    ) {
        return optionService.createOptionGroup(menuId, req);
    }

    @DeleteMapping("/{menuId}/options/{optionGroupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOptionGroup(
            @PathVariable("menuId") Long menuId,
            @PathVariable("optionGroupId") Long optionGroupId
    ) {
        optionService.deleteOptionGroup(menuId, optionGroupId);
    }

}
