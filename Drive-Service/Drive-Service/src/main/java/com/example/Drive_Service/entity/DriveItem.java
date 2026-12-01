package com.example.Drive_Service.entity;


import com.example.Drive_Service.enums.Kind;
import com.example.Drive_Service.enums.Status;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class DriveItem {


    @Id
    private UUID id;


    @Column(nullable = false, unique = true)
    private String name;


    private UUID parentId;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Kind kind;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private long size;
    private String mediaType;


    @Column(nullable = false)
    private Instant createdAt;


    @Version
    private long version;


}
