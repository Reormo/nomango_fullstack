package com.nomango.nomango.data;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.util.PlaceCategoryClassifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
public class PlaceCategoryBackfillRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlaceCategoryBackfillRunner.class);

    private final PlaceRepository placeRepository;

    public PlaceCategoryBackfillRunner(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Place> changedPlaces = new ArrayList<>();

        for (Place place : placeRepository.findAll()) {
            PlaceCategory expected = PlaceCategoryClassifier.reclassify(place);
            if (place.getPlaceCategory() == expected) {
                continue;
            }

            place.setPlaceCategory(expected);
            changedPlaces.add(place);
        }

        if (changedPlaces.isEmpty()) {
            return;
        }

        placeRepository.saveAll(changedPlaces);
        log.info("장소 카테고리 재분류 보정 완료: {}개", changedPlaces.size());
    }
}
