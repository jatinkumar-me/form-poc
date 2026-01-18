import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { SubmissionResponse, FormStep, Product } from '../models/submission.model';

@Injectable({
  providedIn: 'root'
})
export class SubmissionStateService {
  private submissionSubject = new BehaviorSubject<SubmissionResponse | null>(null);
  private currentStepSubject = new BehaviorSubject<number>(0);
  private selectedProductSubject = new BehaviorSubject<Product | null>(null);

  submission$ = this.submissionSubject.asObservable();
  currentStep$ = this.currentStepSubject.asObservable();
  selectedProduct$ = this.selectedProductSubject.asObservable();

  private steps: FormStep[] = [
    { number: 1, title: 'Policy Information', status: 'not_started' },
    { number: 2, title: 'Insured Details', status: 'not_started' },
    { number: 3, title: 'Coverage Details', status: 'not_started' },
    { number: 4, title: 'Risk Information', status: 'not_started' },
    { number: 5, title: 'Exposure Data', status: 'not_started' },
    { number: 6, title: 'Required Documents', status: 'not_started' },
    { number: 7, title: 'Review & Submit', status: 'not_started' }
  ];

  getSteps(): FormStep[] {
    return this.steps;
  }

  setSubmission(submission: SubmissionResponse): void {
    this.submissionSubject.next(submission);
    this.updateStepStatuses(submission);
  }

  getSubmission(): SubmissionResponse | null {
    return this.submissionSubject.value;
  }

  setCurrentStep(step: number): void {
    this.currentStepSubject.next(step);
  }

  getCurrentStep(): number {
    return this.currentStepSubject.value;
  }

  setSelectedProduct(product: Product): void {
    this.selectedProductSubject.next(product);
  }

  getSelectedProduct(): Product | null {
    return this.selectedProductSubject.value;
  }

  private updateStepStatuses(submission: SubmissionResponse): void {
    if (submission.stepStatus) {
      Object.keys(submission.stepStatus).forEach(stepNum => {
        const index = parseInt(stepNum) - 1;
        if (index >= 0 && index < this.steps.length) {
          const status = submission.stepStatus![parseInt(stepNum)];
          this.steps[index].status = this.mapStatus(status);
        }
      });
    }
  }

  private mapStatus(apiStatus: string): 'complete' | 'incomplete' | 'not_started' {
    switch (apiStatus) {
      case 'COMPLETE': return 'complete';
      case 'INCOMPLETE': return 'incomplete';
      default: return 'not_started';
    }
  }

  markStepComplete(stepNumber: number): void {
    const index = stepNumber - 1;
    if (index >= 0 && index < this.steps.length) {
      this.steps[index].status = 'complete';
    }
  }

  reset(): void {
    this.submissionSubject.next(null);
    this.currentStepSubject.next(0);
    this.selectedProductSubject.next(null);
    this.steps.forEach(step => step.status = 'not_started');
  }
}
