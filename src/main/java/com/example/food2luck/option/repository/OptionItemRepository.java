package com.example.food2luck.option.repository;

import com.example.food2luck.option.entity.OptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OptionItemRepository extends JpaRepository<OptionItem, Long> {

    List<OptionItem> findByOptionGroupIdIn(List<Long> optionGroupIds);

    List<OptionItem> findByOptionGroupId(Long optionGroupId);

    void deleteByOptionGroupId(Long optionGroupId);
}
