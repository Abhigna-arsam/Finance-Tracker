package com.financetracker.repository;

import com.financetracker.entity.AnomalyThreshold;
import com.financetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnomalyThresholdRepository extends JpaRepository<AnomalyThreshold, Long> {
    Optional<AnomalyThreshold> findByUserAndCategory(User user, String category);
}
