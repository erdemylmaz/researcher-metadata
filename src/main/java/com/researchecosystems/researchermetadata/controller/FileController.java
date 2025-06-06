package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.service.FileService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/file")
@AllArgsConstructor
public class FileController {
    private final FileService fileService;

    @GetMapping("")
    public Page<FileResponse> listAll(
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return fileService.listAll(pageable);
    }

    @GetMapping("/{fileId}")
    public FileResponse getFile(@PathVariable String fileId) {
        return fileService.getFile(fileId);
    }

    @PostMapping("/upload")
    public FileResponse upload(
            @NotNull @RequestParam("file") MultipartFile file,
            @NotNull @RequestParam("type") FileType type
    ) {
        return fileService.upload(file, type);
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
