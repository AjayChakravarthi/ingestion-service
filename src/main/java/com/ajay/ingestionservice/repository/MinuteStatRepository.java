package com.ajay.ingestionservice.repository;

import com.ajay.ingestionservice.model.MinuteStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MinuteStatRepository extends JpaRepository<MinuteStat, Long> {
}
