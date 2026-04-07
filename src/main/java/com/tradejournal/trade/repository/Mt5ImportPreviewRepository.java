package com.tradejournal.trade.repository;

import com.tradejournal.trade.domain.Mt5ImportPreview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface Mt5ImportPreviewRepository extends JpaRepository<Mt5ImportPreview, String> {

    Optional<Mt5ImportPreview> findByIdAndUserId(String id, String userId);

    @Modifying
    @Query("delete from Mt5ImportPreview p where p.user.id = :userId and p.id = :previewId")
    void deleteByIdAndUserId(@Param("previewId") String previewId, @Param("userId") String userId);

    @Modifying
    @Query("delete from Mt5ImportPreview p where p.createdAt < :threshold")
    void deleteAllOlderThan(@Param("threshold") LocalDateTime threshold);
}
