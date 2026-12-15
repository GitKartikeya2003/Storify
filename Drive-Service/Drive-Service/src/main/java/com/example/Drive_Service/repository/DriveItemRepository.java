package com.example.Drive_Service.repository;


import com.example.Drive_Service.entity.DriveItem;
import com.example.Drive_Service.enums.Status;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DriveItemRepository extends JpaRepository<DriveItem, UUID> {

    List<DriveItem> findByParentIdAndStatusOrderByNameAsc(UUID parentId, Status status);

    boolean existsByParentId(UUID parentId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from DriveItem e where e.id = :id")
    Optional<DriveItem> lockById(@Param("id") UUID id);

}
