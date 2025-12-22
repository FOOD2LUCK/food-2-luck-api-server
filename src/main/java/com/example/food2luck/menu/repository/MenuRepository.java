package com.example.food2luck.menu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.food2luck.menu.entity.Menu;


public interface MenuRepository extends JpaRepository<Menu, Long> {}

