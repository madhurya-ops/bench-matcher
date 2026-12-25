package com.bench.matcher.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "selection")
public class Selection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne
    @JoinColumn(name = "associate_id")
    private Associate associate;

    @ManyToOne
    @JoinColumn(name = "selected_by")
    private AppUser selectedBy;

    private Instant selectedAt = Instant.now();

    protected Selection() { }   // JPA needs an empty constructor

    public Selection(Project project, Associate associate, AppUser selectedBy) {
        this.project = project;
        this.associate = associate;
        this.selectedBy = selectedBy;
    }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public Associate getAssociate() { return associate; }
    public AppUser getSelectedBy() { return selectedBy; }
    public Instant getSelectedAt() { return selectedAt; }
}