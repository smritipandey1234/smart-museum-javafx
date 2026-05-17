package com.museum.frontend.util;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;

import java.time.LocalDateTime;

/**
 * Frontend model for a single feedback entry from the backend.
 *
 * FIX: Added @JsonDeserialize on createdAt so Jackson correctly handles
 *      LocalDateTime from the Spring Boot backend's ISO-8601 format.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackEntry {

    private Long id;
    private String visitorName;
    private String comment;
    private int rating;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdAt;

    public FeedbackEntry() {}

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
