package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.service.CVService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/cv")
@AllArgsConstructor
public class CVController {
    private final CVService cvService;

    @GetMapping("")
    public List<FileResponse> listAll() {
        return cvService.listAll();
    }

    @GetMapping("/{fileId}")
    public FileResponse getFile(@PathVariable String fileId) {
        return cvService.getFile(fileId);
    }

    @PostMapping("/upload")
    public FileResponse upload(@RequestParam("file") MultipartFile file) {
        return cvService.upload(file);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable String fileId) {
        Resource resource = cvService.download(fileId);
        String fileName = cvService
                .getFile(fileId)
                .getTitle();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);

    }
}
