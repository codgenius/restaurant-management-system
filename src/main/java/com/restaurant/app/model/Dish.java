package com.restaurant.app.model;

public class Dish {
        private final long id;
        private final String name;
        private final long priceCents;
        private final int preparationTimeMinutes;
        private final DishCategory category;

        public Dish(long id, String name, long priceCents, int preparationTimeMinutes, DishCategory category) {
                this.id = id;
                this.name = name;
                this.priceCents = priceCents;
                this.preparationTimeMinutes = preparationTimeMinutes;
                this.category = category;
        }

        public long getId() {
                return id;
        }

        public String getName() {
                return name;
        }

        public long getPriceCents() {
                return priceCents;
        }

        public int getPreparationTimeMinutes() {
                return preparationTimeMinutes;
        }

        public DishCategory getCategory() {
                return category;
        }
}
