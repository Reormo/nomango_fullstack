package com.nomango.nomango.dto;

// Update title without overwriting trip dates, region or nullable start coordinates.
public record TripTitleRequestDto(String title) {}
