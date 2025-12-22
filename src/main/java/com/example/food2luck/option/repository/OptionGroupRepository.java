package com.example.food2luck.option.repository;

import com.example.food2luck.option.entity.OptionGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OptionGroupRepository extends JpaRepository<OptionGroup, Long> {

    List<OptionGroup> findByMenuIdIn(List<Long> menuIds);

    List<OptionGroup> findByMenuId(Long menuId);

    void deleteByMenuIdAndOptionGroupId(Long menuId, Long optionGroupId);
}
