package com.museum.explorer.dto;

import java.time.LocalDateTime;

/**
 * DTO for Feedback entries.
 */
public class FeedbackDTO {

    private Long id;
    private String visitorName;
    private String comment;
    private int rating;
    private LocalDateTime createdAt;

    public FeedbackDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVisitorName() { return visitorName; }
    public void setVisitorName(String visitorName) { this.visitorName = visitorName; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
