package com.harborline.carelink.smart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SmartConnectionRepository extends JpaRepository<SmartConnection, UUID> {
    List<SmartConnection> findByOwnerId(UUID ownerId);
}
