package com.bench.matcher.repo;

import com.bench.matcher.model.AssociateStatus;
import com.bench.matcher.model.Selection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SelectionRepository extends JpaRepository<Selection, Long> {
    List<Selection> findByAssociateStatusOrderBySelectedAt(AssociateStatus status);
}