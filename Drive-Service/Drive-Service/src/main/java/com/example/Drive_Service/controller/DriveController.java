package com.example.Drive_Service.controller;


import com.example.Drive_Service.dtos.FileDownload;
import com.example.Drive_Service.dtos.FolderRequest;
import com.example.Drive_Service.entity.DriveItem;
import com.example.Drive_Service.service.DriveService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class DriveController {

    private final DriveService driveService;


    public DriveController(DriveService driveService) {
        this.driveService = driveService;
    }

    @PostMapping("/folders")
    @ResponseStatus(HttpStatus.CREATED)
    public DriveItem folder(@Valid @RequestBody FolderRequest folderRequest) {

        return driveService.createFolder(folderRequest.name(), folderRequest.parentId());
    }


    @GetMapping("/items")
    public List<DriveItem> list(@RequestParam UUID parentId) {

        return driveService.list(parentId);
    }


    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DriveItem upload(@RequestPart("file") MultipartFile file, @RequestParam(required = false) UUID parentId) {

        return driveService.upload(file, parentId);
    }


    @GetMapping("/download")
    public ResponseEntity<StreamingResponseBody> download(UUID id) throws Exception {

        FileDownload download = driveService.download(id);

        try {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment()
                                    .filename(download.name(), StandardCharsets.UTF_8).build().toString())
                    .header("X-Content-Type-Options", "nosniff")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(download.size()).body(download::writeTo);
        } catch (RuntimeException failure) {
            download.close();
            throw failure;
        }
    }


    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        driveService.delete(id);
    }
}
