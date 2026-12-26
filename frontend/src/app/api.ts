import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Associate {
  id: number;
  employeeId: string;
  fullName: string;
  experienceYears: number;
  availableFrom: string;
  status: string;
  skills: string[];
}
export interface AssociateForm {
  employeeId: string;
  fullName: string;
  experienceYears: number;
  availableFrom: string;
  skills: string[];
}
export interface Project {
  id: number;
  name: string;
  minExperience: number;
  startDate: string;
  createdBy: string;
  skills: string[];
}
export interface ProjectForm {
  name: string;
  minExperience: number;
  startDate: string;
  skills: string[];
}
export interface Match {
  associate: Associate;
  score: number;
  matchedSkills: string[];
  missingSkills: string[];
}
export interface Selection {
  id: number;
  projectName: string;
  selectedBy: string;
  selectedAt: string;
  associate: Associate;
}
export interface Summary {
  onBench: number;
  selected: number;
  allocated: number;
}

/** Every call to the Spring Boot API lives here. */
@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);

  skills() { return this.http.get<string[]>('/api/skills'); }
  bench() { return this.http.get<Associate[]>('/api/associates'); }
  summary() { return this.http.get<Summary>('/api/associates/summary'); }
  addAssociate(form: AssociateForm) { return this.http.post<Associate>('/api/associates', form); }
  updateAssociate(id: number, form: AssociateForm) {
    return this.http.put<Associate>(`/api/associates/${id}`, form);
  }
  release(id: number) { return this.http.patch<Associate>(`/api/associates/${id}/release`, {}); }
  selections() { return this.http.get<Selection[]>('/api/selections'); }

  projects() { return this.http.get<Project[]>('/api/projects'); }
  addProject(form: ProjectForm) { return this.http.post<Project>('/api/projects', form); }
  matches(id: number) { return this.http.get<Match[]>(`/api/projects/${id}/matches`); }
  postSelection(id: number, associateIds: number[]) {
    return this.http.post<Selection[]>(`/api/projects/${id}/selections`, { associateIds });
  }

  chat(message: string) { return this.http.post<{ reply: string }>('/api/chat', { message }); }
}

/** Picks a readable message out of a failed request. */
export function errorText(e: HttpErrorResponse): string {
  return e.error?.message ?? 'Something went wrong. Is the backend running?';
}