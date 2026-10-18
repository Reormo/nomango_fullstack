package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findByTheme(String theme);

    List<Place> findByRegion(String region);

    List<Place> findByRegionAndTheme(String region, String theme);

    List<Place> findByDestinationOrderByNameAsc(Destination destination);

    @Query("""
            select p from Place p
            where lower(p.name) like lower(concat('%', :keyword, '%'))
               or lower(p.region) like lower(concat('%', :keyword, '%'))
               or lower(p.theme) like lower(concat('%', :keyword, '%'))
               or lower(p.address) like lower(concat('%', :keyword, '%'))
            order by p.name asc
            """)
    List<Place> searchByKeyword(@Param("keyword") String keyword);
}
