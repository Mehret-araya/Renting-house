package com.betoch.model;

public record Neighborhood(long id, String name) {
    @Override public String toString() { return name; }
}
