package com.MuhammadNurmajiid.backend.service;

import com.MuhammadNurmajiid.backend.model.Score;
import com.MuhammadNurmajiid.backend.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ScoreService {
    @Autowired
    private ScoreRepository scoreRepository;

    public Score createScore(Score score) {
        scoreRepository.save(score);
        return score;
    }

    public Optional<Score> getScoreById(UUID scoreId) {
        return scoreRepository.findById(scoreId);
    }

    public List<Score> getAllScores() {
        return scoreRepository.findAll();
    }

    public List<Score> getRecentScores() {
        return scoreRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Score> getScoreAboveValue(Integer minValue) {
        return scoreRepository.findByPointGreaterThan(minValue);
    }

    public void deleteScore(UUID scoreId) {
        Score score = scoreRepository.findById(scoreId)
                .orElseThrow(() -> new RuntimeException("Score not found with ID: " + scoreId));
        scoreRepository.delete(score);
    }

    public List<Score> getLeaderboard(Integer limit) {
        return scoreRepository.findTopScores(PageRequest.of(0, limit));
    }
}