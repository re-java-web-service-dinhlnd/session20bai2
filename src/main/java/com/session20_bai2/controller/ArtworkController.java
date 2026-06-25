package com.session20_bai2.controller;

import com.session20_bai2.dto.ArtworkDTO;
import com.session20_bai2.service.ArtworkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gallery")
public class ArtworkController {

    private final ArtworkService artworkService;

    public ArtworkController(ArtworkService artworkService) {
        this.artworkService = artworkService;
    }

    @GetMapping("/artworks")
    public ResponseEntity<List<ArtworkDTO>> getArtworks() {
        List<ArtworkDTO> artworks = artworkService.getArtworks();
        return ResponseEntity.ok(artworks);
    }
}
