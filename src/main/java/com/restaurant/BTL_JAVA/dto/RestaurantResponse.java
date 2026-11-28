package com.restaurant.BTL_JAVA.dto;

import java.math.BigDecimal;
import java.util.List;

import com.restaurant.BTL_JAVA.entity.MenuItem;
import com.restaurant.BTL_JAVA.entity.Restaurant;

public record RestaurantResponse(
        Long id,
        String name,
        String cuisine,
        String address,
        String description,
        String phone,
        String openingHours,
        Long priceMin,
        Long priceMax,
        BigDecimal rating,
        Double latitude,
        Double longitude,
        Double distanceKm,
        String imageUrl,
        List<MenuItemResponse> menuItems) {

    public record MenuItemResponse(
            Long id,
            String name,
            Long price,
            String description) {

        public static MenuItemResponse from(MenuItem m) {
            return new MenuItemResponse(m.getId(), m.getName(), m.getPrice(), m.getDescription());
        }
    }

    public static RestaurantResponse from(Restaurant r, Double distanceKm) {
        List<MenuItemResponse> items = r.getMenuItems() == null
                ? List.of()
                : r.getMenuItems().stream().map(MenuItemResponse::from).toList();

        return new RestaurantResponse(r.getId(), r.getName(), r.getCuisine(), r.getAddress(),
                r.getDescription(), r.getPhone(), r.getOpeningHours(), r.getPriceMin(), r.getPriceMax(),
                r.getRating(), r.getLatitude(), r.getLongitude(), distanceKm, r.getImageUrl(), items);
    }
}