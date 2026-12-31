package com.betoch.model;

public record Landmark(String name, double latitude, double longitude) {
    @Override public String toString() { return name; }
}
