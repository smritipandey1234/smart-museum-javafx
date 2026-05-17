package com.museum.frontend.util;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Frontend model for feedback summary (average rating + total count).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackSummary {

    private double averageRating;
    private long totalCount;

    public FeedbackSummary() {}

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long totalCount) { this.totalCount = totalCount; }
}
