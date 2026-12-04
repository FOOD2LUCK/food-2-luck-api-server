package com.example.food2luck.truck.dto;

import java.util.List;

public class TruckPublicDetailResponse {

    public TruckCard truck;
    public List<MenuInfo> menus;

    public TruckPublicDetailResponse(TruckCard truck, List<MenuInfo> menus) {
        this.truck = truck;
        this.menus = menus;
    }

    public static class TruckInfo {
        public Long truck_id;
        public String truck_name;
        public String description;
        public String truck_main_image;
        public String category;

        public TruckInfo(Long id, String name, String desc, String img, String cat) {
            this.truck_id = id;
            this.truck_name = name;
            this.description = desc;
            this.truck_main_image = img;
            this.category = cat;
        }
    }

    public static class MenuInfo {
        public Long menu_id;
        public String menu_name;
        public String description;
        public int price;
        public String menu_image;
        public boolean is_available;
        public InventoryInfo inventory;
        public List<OptionGroupInfo> option_groups;

        public MenuInfo(Long menuId, String menuName, int price, String menuImage, boolean isAvailable,
                        InventoryInfo inventory, List<OptionGroupInfo> optionGroups) {
            this.menu_id = menuId;
            this.menu_name = menuName;
            this.description = null;
            this.price = price;
            this.menu_image = menuImage;
            this.is_available = isAvailable;
            this.inventory = inventory;
            this.option_groups = optionGroups;
        }
    }

    public static class InventoryInfo {
        public int stock_quantity;
        public boolean is_available;

        public InventoryInfo(int stockQuantity, boolean isAvailable) {
            this.stock_quantity = stockQuantity;
            this.is_available = isAvailable;
        }
    }

    public static class OptionGroupInfo {
        public Long option_group_id;
        public String title;
        public boolean is_required;
        public List<OptionItemInfo> items;

        public OptionGroupInfo(Long id, String title, boolean required, List<OptionItemInfo> items) {
            this.option_group_id = id;
            this.title = title;
            this.is_required = required;
            this.items = items;
        }
    }

    public static class OptionItemInfo {
        public Long option_item_id;
        public String item_text;

        public OptionItemInfo(Long id, String text) {
            this.option_item_id = id;
            this.item_text = text;
        }
    }
}
