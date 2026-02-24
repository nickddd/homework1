package com.example.homework.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.homework.service.ThumbnailService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/thumbnails")
public class ThumbnailController {

    @Autowired
    private ThumbnailService thumbnailService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadAndResize(
            @RequestParam("images") List<MultipartFile> files,
            @RequestParam(name = "width", required = false) Integer width,
            @RequestParam(name = "height", required = false) Integer height,
            @RequestParam(name = "preset", required = false) String preset) {
        try {
            // 处理文件上传和生成缩略图
            var thumbnails = thumbnailService.createThumbnails(files, width, height, preset);
            return ResponseEntity.status(HttpStatus.CREATED).body(thumbnails);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing images");
        }
    }

    @GetMapping("/retrieve/{filename}")
    public ResponseEntity<?> getThumbnail(@PathVariable String filename) {
        try {
            byte[] thumbnail = thumbnailService.getThumbnail(filename);
            return ResponseEntity.ok(thumbnail);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Thumbnail not found");
        }
    }
}