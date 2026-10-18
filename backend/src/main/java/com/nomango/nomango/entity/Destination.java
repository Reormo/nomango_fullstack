package com.nomango.nomango.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "destination",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_destination_code",
                columnNames = "code"
        )
)
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "country_name", nullable = false, length = 100)
    private String countryName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private DestinationScope scope;

    public Destination() {
    }

    public Destination(
            String code,
            String name,
            String countryCode,
            String countryName,
            DestinationScope scope
    ) {
        this.code = code;
        this.name = name;
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.scope = scope;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public DestinationScope getScope() {
        return scope;
    }
}