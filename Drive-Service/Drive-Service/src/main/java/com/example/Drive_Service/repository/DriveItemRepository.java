package com.example.Drive_Service.repository;


import com.example.Drive_Service.entity.DriveItem;
import com.example.Drive_Service.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DriveItemRepository extends JpaRepository<DriveItem, Long> {

    List<DriveItem> findByParentIdAndStatusOrderByNameAsc(UUID parentId, Status status);

    boolean existsByParentId(UUID parentId);

}
