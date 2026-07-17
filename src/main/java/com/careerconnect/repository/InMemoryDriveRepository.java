package com.careerconnect.repository;

import com.careerconnect.model.PlacementDrive;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryDriveRepository implements DriveRepository {

    private final Map<String, PlacementDrive> store = new ConcurrentHashMap<>();

    @Override public PlacementDrive save(PlacementDrive drive) {
        store.put(drive.getId(), drive);
        return drive;
    }
    @Override public Optional<PlacementDrive> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }
    @Override public List<PlacementDrive> findAll() { return new ArrayList<>(store.values()); }
    @Override public List<PlacementDrive> findByCompanyId(String companyId) {
        return store.values().stream()
                .filter(d -> d.getCompanyId().equals(companyId))
                .collect(Collectors.toList());
    }
}
