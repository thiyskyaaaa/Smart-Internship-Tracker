package com.careerai.tracker.repository;

import com.careerai.tracker.model.ApplicationStage;
import com.careerai.tracker.model.InternshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InternshipApplicationRepository extends JpaRepository<InternshipApplication, UUID> {

    List<InternshipApplication> findAllByUser_IdOrderByUpdatedAtDesc(UUID userId);

    @Query("""
            select a
            from InternshipApplication a
            join fetch a.user u
            where a.deadline >= :now
              and a.deadline <= :upper
              and a.stage <> :finalStage
              and (a.lastRemindedAt is null or a.lastRemindedAt < :nowMinusOneDay)
            """)
    List<InternshipApplication> findDueForReminders(
            @Param("now") Instant now,
            @Param("upper") Instant upper,
            @Param("finalStage") ApplicationStage finalStage,
            @Param("nowMinusOneDay") Instant nowMinusOneDay
    );
}

