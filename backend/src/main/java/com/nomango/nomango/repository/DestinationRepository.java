package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    Optional<Destination> findByCode(String code);

    Optional<Destination> findByName(String name);
}