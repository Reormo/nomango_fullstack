package com.nomango.nomango.repository;

/** Projection for place-scoped count queries; absent rows mean zero. */
public interface PlaceCountProjection {
    Long getPlaceId();
    Long getItemCount();
}
