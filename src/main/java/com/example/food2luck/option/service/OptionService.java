package com.example.food2luck.option.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.option.dto.OptionGroupCreateRequest;
import com.example.food2luck.option.dto.OptionGroupCreateResponse;
import com.example.food2luck.option.entity.OptionGroup;
import com.example.food2luck.option.repository.OptionGroupRepository;
import com.example.food2luck.option.repository.OptionItemRepository;

@Service
public class OptionService {

    private final OptionGroupRepository optionGroupRepository;
    private final OptionItemRepository optionItemRepository;
    private final MenuRepository menuRepository;

    public OptionService(OptionGroupRepository optionGroupRepository, 
            OptionItemRepository optionItemRepository, 
            MenuRepository menuRepository) {
        this.optionGroupRepository = optionGroupRepository;
        this.optionItemRepository = optionItemRepository;
        this.menuRepository = menuRepository;
    }

    @Transactional
    public OptionGroupCreateResponse createOptionGroup(Long menuId, OptionGroupCreateRequest req) {

        if (menuId == null) throw new IllegalArgumentException("menu_id는 필수입니다.");
        if (req == null) throw new IllegalArgumentException("body는 필수입니다.");
        if (req.title == null || req.title.isBlank()) throw new IllegalArgumentException("title은 필수입니다.");
        if (req.isRequired == null) throw new IllegalArgumentException("is_required는 필수입니다.");

        // menu 존재 확인
        if (!menuRepository.existsById(menuId)) {
            throw new IllegalArgumentException("존재하지 않는 메뉴입니다.");
        }

        OptionGroup saved = optionGroupRepository.save(
                new OptionGroup(menuId, req.title, req.isRequired)
        );

        return new OptionGroupCreateResponse(saved.getOptionGroupId());
    }

    @Transactional
    public void deleteOptionGroup(Long menuId, Long optionGroupId) {

        if (menuId == null) throw new IllegalArgumentException("menu_id는 필수입니다.");
        if (optionGroupId == null) throw new IllegalArgumentException("option_group_id는 필수입니다.");

        // 1) 그룹 존재 + menu 소속 검증
        OptionGroup group = optionGroupRepository.findById(optionGroupId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 옵션 그룹입니다."));

        if (!Objects.equals(group.getMenuId(), menuId)) {
            throw new IllegalArgumentException("해당 메뉴의 옵션 그룹이 아닙니다.");
        }

        // 2) 하위 아이템 먼저 삭제
        optionItemRepository.deleteByOptionGroupId(optionGroupId);

        // 3) 그룹 삭제
        optionGroupRepository.deleteById(optionGroupId);
    }
}
