import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Associate, AssociateForm, Selection, Summary, errorText } from '../api';

const emptyForm = (): AssociateForm => ({
  employeeId: '', fullName: '', experienceYears: 0, availableFrom: '', skills: [],
});

@Component({
  selector: 'app-rmg',
  imports: [FormsModule, DatePipe],
  templateUrl: './rmg.html',
})
export class Rmg {
  private api = inject(Api);

  skills = signal<string[]>([]);
  bench = signal<Associate[]>([]);
  selections = signal<Selection[]>([]);
  summary = signal<Summary | null>(null);
  message = signal('');
  error = signal('');
  editingId = signal<number | null>(null);
  form = signal<AssociateForm>(emptyForm());

  constructor() {
    this.api.skills().subscribe((s) => this.skills.set(s));
    this.refresh();
  }

  refresh() {
    this.api.bench().subscribe((b) => this.bench.set(b));
    this.api.selections().subscribe((s) => this.selections.set(s));
    this.api.summary().subscribe((s) => this.summary.set(s));
  }

  toggleSkill(skill: string) {
    this.form.update((f) => ({
      ...f,
      skills: f.skills.includes(skill) ? f.skills.filter((s) => s !== skill) : [...f.skills, skill],
    }));
  }

  edit(a: Associate) {
    this.editingId.set(a.id);
    this.form.set({
      employeeId: a.employeeId, fullName: a.fullName, experienceYears: a.experienceYears,
      availableFrom: a.availableFrom, skills: [...a.skills],
    });
  }

  cancelEdit() {
    this.editingId.set(null);
    this.form.set(emptyForm());
  }

  save() {
    const id = this.editingId();
    const request = id ? this.api.updateAssociate(id, this.form()) : this.api.addAssociate(this.form());
    request.subscribe({
      next: (a) => { this.cancelEdit(); this.done(`${a.fullName} saved`); },
      error: (e) => this.fail(e),
    });
  }

  release(s: Selection) {
    if (!confirm(`Remove ${s.associate.fullName} from the bench for ${s.projectName}?`)) {
      return;
    }
    this.api.release(s.associate.id).subscribe({
      next: (a) => this.done(`${a.fullName} removed from the bench`),
      error: (e) => this.fail(e),
    });
  }

  private done(text: string) {
    this.error.set('');
    this.message.set(text);
    this.refresh();
  }

  private fail(e: any) {
    this.message.set('');
    this.error.set(errorText(e));
  }
}