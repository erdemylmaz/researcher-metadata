package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.service.FileService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/file")
@AllArgsConstructor
public class FileController {
    private final FileService fileService;

    @GetMapping("")
    public List<FileResponse> listAll() {
        return fileService.listAll();
    }

    @GetMapping("/{fileId}")
    public FileResponse getFile(@PathVariable String fileId) {
        return fileService.getFile(fileId);
    }

    @PostMapping("/upload")
    public FileResponse upload(@RequestParam("file") MultipartFile file) {
        return fileService.upload(file);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable String fileId) {
        Resource resource = fileService.download(fileId);
        String fileName = fileService
                .getFile(fileId)
                .getTitle();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);

    }
}
