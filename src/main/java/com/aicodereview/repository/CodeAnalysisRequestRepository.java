package com.aicodereview.repository;

import com.aicodereview.entity.CodeAnalysisRequest;
import com.aicodereview.entity.AnalysisStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CodeAnalysisRequestRepository extends JpaRepository<CodeAnalysisRequest, Long> {
	
	
	  // Find requests by status
    List<CodeAnalysisRequest> findByStatus(AnalysisStatus status);
    
    // Find requests by language
    List<CodeAnalysisRequest> findByLanguage(String language);
    
    // Find recent requests (last 24 hours)
    @Query("SELECT r FROM CodeAnalysisRequest r WHERE r.createdAt > :since ORDER BY r.createdAt DESC")
    List<CodeAnalysisRequest> findRecentRequests(LocalDateTime since);
    
    // Count requests by status
    long countByStatus(AnalysisStatus status);
    
    // Find requests with high complexity
    @Query("SELECT r FROM CodeAnalysisRequest r WHERE r.complexityScore > :threshold")
    List<CodeAnalysisRequest> findHighComplexityRequests(Integer threshold);

}
