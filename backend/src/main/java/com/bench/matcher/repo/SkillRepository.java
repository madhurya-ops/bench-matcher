package com.bench.matcher.repo;

import com.bench.matcher.model.Skill;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByNameIn(Collection<String> names);
}