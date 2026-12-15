package com.example.Drive_Service.service;


import com.example.Drive_Service.entity.DriveItem;
import com.example.Drive_Service.enums.Kind;
import com.example.Drive_Service.enums.Status;
import com.example.Drive_Service.exception.ResourceNotFoundException;
import com.example.Drive_Service.repository.DriveItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ItemService {


    private final DriveItemRepository itemRepository;

    public ItemService(DriveItemRepository repository) {
        this.itemRepository = repository;
    }


    @Transactional
    public DriveItem create(String name, UUID parentId, Kind kind, long size, String mediaType) {

        Set<String> reserved = Set.of(
                "CON", "PRN", "AUX", "NUL",
                "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
                "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
        );

        if (name == null || name.isBlank() || name.length() > 255
                || name.equals(".") || name.equals("..")
                || name.contains("/") || name.contains("\\")
                || name.chars().anyMatch(c -> "*/?<>|\"".indexOf(c) >= 0)
                || name.chars().anyMatch(Character::isISOControl)
                || name.endsWith(".") || name.endsWith(" ")
                || reserved.contains(name.toUpperCase(Locale.ROOT))
        ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid naming of the file");
        }


        if (parentId != null) {

            DriveItem parent = itemRepository.lockById(parentId).orElseThrow(ResourceNotFoundException::new);

            if (parent.getKind() == Kind.FOLDER || parent.getStatus() != Status.READY) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parent must be a ready folder");
            }
        }

        return itemRepository.saveAndFlush(new DriveItem(name, parentId, kind, size, mediaType));

    }


    @Transactional
    public List<DriveItem> list(UUID parentId) {

        if (parentId != null) {

            DriveItem parent = get(parentId);
            if (parent.getKind() == Kind.FOLDER) {

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parent must be a folder");
            }
        }

        return itemRepository.findByParentIdAndStatusOrderByNameAsc(parentId, Status.READY);
    }


    @Transactional
    public DriveItem get(UUID id) {
        DriveItem item = itemRepository.findById(id).orElseThrow(ResourceNotFoundException::new);
        if (item.getStatus() != Status.READY) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "item is not ready");
        }
        return item;
    }

    @Transactional
    public DriveItem ready(UUID id) {

        DriveItem item = itemRepository.lockById(id).orElseThrow(ResourceNotFoundException::new);

        if (item.getStatus() != Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "upload is no longer pending");
        }
        item.setStatus(Status.READY);
        return item;
    }


    @Transactional
    public DriveItem delete(UUID id) {


        DriveItem item = itemRepository.lockById(id).orElseThrow(ResourceNotFoundException::new);
        if (item.getStatus() != Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "upload is still pending");
        }


        if (item.getKind() == Kind.FOLDER && itemRepository.existsByParentId(id)) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "Folder is not empty");
        }


        item.setStatus(Status.DELETING);
        return item;

    }


    @Transactional
    public void remove(UUID id) {

        DriveItem item = itemRepository.lockById(id).orElseThrow(ResourceNotFoundException::new);
        itemRepository.deleteById(id);

    }


}
