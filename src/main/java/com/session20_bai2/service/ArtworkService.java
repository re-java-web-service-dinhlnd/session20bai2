package com.session20_bai2.service;

import com.session20_bai2.dto.ArtworkDTO;
import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.Artwork;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.ArtworkRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public ArtworkService(ArtworkRepository artworkRepository, AccountRepository accountRepository) {
        this.artworkRepository = artworkRepository;
        this.accountRepository = accountRepository;
    }

    public List<ArtworkDTO> getArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        List<Artwork> allArtworks = artworkRepository.findAll();

        boolean isAdmin = authorities.stream()
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        if (isAdmin) {
            return allArtworks.stream()
                    .map(artwork -> new ArtworkDTO(
                            artwork.getId(),
                            artwork.getTitle(),
                            artwork.getDescription(),
                            artwork.getIsPublished(),
                            artwork.getOwner().getId()
                    ))
                    .collect(Collectors.toList());
        }

        Account currentAccount = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return allArtworks.stream()
                .filter(artwork -> artwork.getIsPublished() || artwork.getOwner().getId().equals(currentAccount.getId()))
                .map(artwork -> new ArtworkDTO(
                        artwork.getId(),
                        artwork.getTitle(),
                        artwork.getDescription(),
                        artwork.getIsPublished(),
                        artwork.getOwner().getId()
                ))
                .collect(Collectors.toList());
    }
}
