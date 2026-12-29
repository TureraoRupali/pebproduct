package com.harborline.carelink.smart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImportJobItemRepository extends JpaRepository<ImportJobItem, UUID> {
    List<ImportJobItem> findByJobId(UUID jobId);
}
