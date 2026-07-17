package com.careerconnect.model;

/** Entity representing an organization participating in placements. */
public class Company {

    private final String id;
    private final String name;
    private final String sector;
    private final String description;

    public Company(String id, String name, String sector, String description) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name must not be blank");
        this.id = id.trim();
        this.name = name.trim();
        this.sector = sector == null ? "" : sector.trim();
        this.description = description == null ? "" : description.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSector() { return sector; }
    public String getDescription() { return description; }
}
