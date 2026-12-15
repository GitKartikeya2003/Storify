package com.example.Drive_Service.entity;


import com.example.Drive_Service.enums.Kind;
import com.example.Drive_Service.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "drive-items")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class DriveItem {


    @Id
    private UUID id;


    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    public UUID parentId;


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

    public DriveItem(String name,UUID parentId,Kind kind,long size,String mediaType)
    {
        this.id=UUID.randomUUID();
        this.name=name;
        this.parentId=parentId;
        this.kind=kind;
        this.size=size;
        this.mediaType=mediaType;
        this.status = kind ==Kind.FOLDER ? Status.READY : Status.PENDING;
        this.createdAt=Instant.now();
    }


}
