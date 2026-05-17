package com.museum.explorer.service;

import com.museum.explorer.dto.FeedbackDTO;
import com.museum.explorer.entity.Feedback;
import com.museum.explorer.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public FeedbackDTO submitFeedback(FeedbackDTO dto) {
        if (dto.getRating() < 1 || dto.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        Feedback entity = new Feedback();
        entity.setVisitorName(dto.getVisitorName());
        entity.setComment(dto.getComment());
        entity.setRating(dto.getRating());
        Feedback saved = feedbackRepository.save(entity);
        return toDTO(saved);
    }

    public List<FeedbackDTO> getAllFeedback() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public double getAverageRating() {
        Double avg = feedbackRepository.getAverageRating();
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public long getTotalCount() {
        return feedbackRepository.getTotalCount();
    }

    private FeedbackDTO toDTO(Feedback f) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(f.getId());
        dto.setVisitorName(f.getVisitorName());
        dto.setComment(f.getComment());
        dto.setRating(f.getRating());
        dto.setCreatedAt(f.getCreatedAt());
        return dto;
    }
}
