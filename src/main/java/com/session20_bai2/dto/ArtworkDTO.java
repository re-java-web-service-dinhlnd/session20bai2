package com.session20_bai2.dto;

public class ArtworkDTO {

    private Long id;
    private String title;
    private String description;
    private Boolean isPublished;
    private Long ownerId;

    public ArtworkDTO(Long id, String title, String description, Boolean isPublished, Long ownerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.isPublished = isPublished;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsPublished() {
        return isPublished;
    }

    public void setIsPublished(Boolean isPublished) {
        this.isPublished = isPublished;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
