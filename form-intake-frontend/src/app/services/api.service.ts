import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Product,
  ReferenceItem,
  SubmissionCreateRequest,
  SubmissionResponse,
  StepUpdateRequest,
  ValidationResult,
  SubmissionConfirmation
} from '../models/submission.model';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private baseUrl = 'http://localhost:8080/api/v1';

  constructor(private http: HttpClient) {}

  // Products
  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.baseUrl}/reference/products`);
  }

  // Reference Data
  getCoverageTypes(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/coverage-types`);
  }

  getLimits(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/limits`);
  }

  getDeductibles(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/deductibles`);
  }

  getStates(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/states`);
  }

  getTerritories(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/territories`);
  }

  getYesNo(): Observable<ReferenceItem[]> {
    return this.http.get<ReferenceItem[]>(`${this.baseUrl}/reference/yes-no`);
  }

  // Submissions
  createSubmission(request: SubmissionCreateRequest): Observable<SubmissionResponse> {
    return this.http.post<SubmissionResponse>(`${this.baseUrl}/submissions`, request);
  }

  getSubmission(id: string): Observable<SubmissionResponse> {
    return this.http.get<SubmissionResponse>(`${this.baseUrl}/submissions/${id}`);
  }

  updateStep(id: string, request: StepUpdateRequest): Observable<SubmissionResponse> {
    return this.http.put<SubmissionResponse>(`${this.baseUrl}/submissions/${id}/step`, request);
  }

  validateStep(id: string, stepNumber: number, data: any): Observable<ValidationResult> {
    const params = new HttpParams().set('stepNumber', stepNumber.toString());
    return this.http.post<ValidationResult>(
      `${this.baseUrl}/submissions/${id}/validate-step`,
      data,
      { params }
    );
  }

  finalSubmit(id: string): Observable<SubmissionConfirmation> {
    return this.http.post<SubmissionConfirmation>(`${this.baseUrl}/submissions/${id}/submit`, {});
  }
}
