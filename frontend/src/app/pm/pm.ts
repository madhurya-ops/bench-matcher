import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Match, Project, ProjectForm, errorText } from '../api';
import { Auth } from '../auth';

const emptyForm = (): ProjectForm => ({ name: '', minExperience: 0, startDate: '', skills: [] });

@Component({
  selector: 'app-pm',
  imports: [FormsModule, DatePipe],
  templateUrl: './pm.html',
})
export class Pm {
  private api = inject(Api);
  private auth = inject(Auth);

  skills = signal<string[]>([]);
  projects = signal<Project[]>([]);
  current = signal<Project | null>(null);
  matches = signal<Match[]>([]);
  chosen = signal<number[]>([]);
  message = signal('');
  error = signal('');
  form = signal<ProjectForm>(emptyForm());

  // A manager can post selections only for projects they created.
  isMine = computed(() => this.current()?.createdBy === this.auth.session()?.username);

  constructor() {
    this.api.skills().subscribe((s) => this.skills.set(s));
    this.loadProjects();
  }

  loadProjects() {
    this.api.projects().subscribe((p) => this.projects.set(p));
  }

  toggleSkill(skill: string) {
    this.form.update((f) => ({
      ...f,
      skills: f.skills.includes(skill) ? f.skills.filter((s) => s !== skill) : [...f.skills, skill],
    }));
  }

  createProject() {
    this.api.addProject(this.form()).subscribe({
      next: (p) => {
        this.form.set(emptyForm());
        this.loadProjects();
        this.open(p);
        this.message.set(`${p.name} created`);
      },
      error: (e) => this.fail(e),
    });
  }

  open(project: Project) {
    this.current.set(project);
    this.message.set('');
    this.error.set('');
    this.loadMatches(project.id);
  }

  toggleChosen(id: number) {
    this.chosen.update((ids) => (ids.includes(id) ? ids.filter((i) => i !== id) : [...ids, id]));
  }

  postSelection() {
    const project = this.current()!;
    this.api.postSelection(project.id, this.chosen()).subscribe({
      next: (s) => {
        this.error.set('');
        this.message.set(`${s.length} associate(s) posted to RMG`);
        this.loadMatches(project.id);
      },
      error: (e) => { this.fail(e); this.loadMatches(project.id); },
    });
  }

  private loadMatches(id: number) {
    this.chosen.set([]);
    this.api.matches(id).subscribe((m) => this.matches.set(m));
  }

  private fail(e: any) {
    this.message.set('');
    this.error.set(errorText(e));
  }
}