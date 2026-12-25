package com.bench.matcher.repo;

import com.bench.matcher.model.Associate;
import com.bench.matcher.model.AssociateStatus;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssociateRepository extends JpaRepository<Associate, Long> {
    List<Associate> findByStatusOrderByFullName(AssociateStatus status);

    long countByStatus(AssociateStatus status);

    boolean existsByEmployeeId(String employeeId);

    // Locks the rows so two managers cannot select the same person at once.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Associate a where a.id in :ids order by a.id")
    List<Associate> lockByIds(@Param("ids") Collection<Long> ids);
}