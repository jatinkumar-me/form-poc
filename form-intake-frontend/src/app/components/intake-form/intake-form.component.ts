import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { SubmissionStateService } from '../../services/submission-state.service';
import { ReferenceItem, PRODUCT_CONFIGS } from '../../models/submission.model';

@Component({
  selector: 'app-intake-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './intake-form.component.html',
  styleUrls: ['./intake-form.component.css']
})
export class IntakeFormComponent implements OnInit {
  currentStep = 1;
  maxSteps = 7;
  form!: FormGroup;
  submissionId: string = '';
  productId: string = '';
  saving = false;
  submitting = false;

  // Reference data
  states: ReferenceItem[] = [];
  coverageTypes: ReferenceItem[] = [];
  limits: ReferenceItem[] = [];
  deductibles: ReferenceItem[] = [];
  territories: ReferenceItem[] = [];
  yesNo: ReferenceItem[] = [];

  steps = [
    { number: 1, title: 'Policy Information', icon: '📋' },
    { number: 2, title: 'Insured Details', icon: '🏢' },
    { number: 3, title: 'Coverage Details', icon: '🛡️' },
    { number: 4, title: 'Risk Information', icon: '⚠️' },
    { number: 5, title: 'Exposure Data', icon: '📊' },
    { number: 6, title: 'Required Documents', icon: '📎' },
    { number: 7, title: 'Review & Submit', icon: '✅' }
  ];

  constructor(
    private fb: FormBuilder,
    private apiService: ApiService,
    private stateService: SubmissionStateService,
    private router: Router
  ) {
    this.initializeForm();
  }

  ngOnInit(): void {
    const submission = this.stateService.getSubmission();
    if (!submission) {
      this.router.navigate(['/']);
      return;
    }

    this.submissionId = submission.id;
    this.productId = submission.productId;
    this.currentStep = this.stateService.getCurrentStep();

    this.loadReferenceData();
    this.populateFormFromSubmission(submission);
  }

  initializeForm(): void {
    this.form = this.fb.group({
      // Step 1: Policy Information
      policyNumber: ['', Validators.required],
      effectiveDate: ['', Validators.required],
      expirationDate: ['', Validators.required],

      // Step 2: Insured Details
      insuredName: ['', Validators.required],
      businessDescription: [''],
      address: ['', Validators.required],
      city: ['', Validators.required],
      state: ['', Validators.required],
      zip: ['', Validators.required],
      dotMcNumber: [''],
      contactPerson: ['', Validators.required],
      phone: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],

      // Step 3: Coverage Details
      coverageTypes: [[], Validators.required],
      limitPerVehicle: [''],
      limitPerOccurrence: [''],
      apdPhysicalDamageLimit: [''],
      limitPerItem: [''],
      deductible: ['', Validators.required],

      // Step 4: Risk Information
      radiusOfOperation: [''],
      commoditiesHauled: [''],
      securityMeasures: [''],
      garagingState: [''],
      primaryGaragingZip: [''],
      maintenanceProgramDocumented: [''],
      storageLocationSecurity: [''],
      territoryOfUse: [''],
      formalRecallPlan: [''],
      qualityCertifications: [''],

      // Step 5: Exposure Data
      vehicleSchedule: [''],
      equipmentSchedule: [''],
      annualSalesRevenue: [''],
      productTypes: [''],
      distributionChannels: ['']
    });
  }

  loadReferenceData(): void {
    this.apiService.getStates().subscribe(data => this.states = data);
    this.apiService.getCoverageTypes().subscribe(data => this.coverageTypes = data);
    this.apiService.getLimits().subscribe(data => this.limits = data);
    this.apiService.getDeductibles().subscribe(data => this.deductibles = data);
    this.apiService.getTerritories().subscribe(data => this.territories = data);
    this.apiService.getYesNo().subscribe(data => this.yesNo = data);
  }

  populateFormFromSubmission(submission: any): void {
    Object.keys(submission).forEach(key => {
      if (this.form.contains(key) && submission[key] !== null) {
        this.form.patchValue({ [key]: submission[key] });
      }
    });
  }

  getStepFields(step: number): string[] {
    const config = PRODUCT_CONFIGS[this.productId];
    if (!config) return [];

    switch (step) {
      case 1:
        return ['policyNumber', 'effectiveDate', 'expirationDate'];
      case 2:
      case 3:
      case 4:
      case 5:
        const stepConfig = config.steps.find(s => s.stepNumber === step);
        return stepConfig ? stepConfig.fields : [];
      case 6:
        return ['documents'];
      default:
        return [];
    }
  }

  isFieldVisible(field: string): boolean {
    const stepFields = this.getStepFields(this.currentStep);
    return stepFields.includes(field);
  }

  goToStep(step: number): void {
    if (step >= 1 && step <= this.maxSteps) {
      this.currentStep = step;
      this.stateService.setCurrentStep(step);
    }
  }

  nextStep(): void {
    if (this.currentStep === 7) {
      this.submitFinal();
      return;
    }

    this.saveCurrentStep().subscribe({
      next: () => {
        if (this.currentStep < this.maxSteps) {
          this.currentStep++;
          this.stateService.setCurrentStep(this.currentStep);
        }
      },
      error: () => {
        alert('Failed to save step. Please check your inputs and try again.');
      }
    });
  }

  prevStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
      this.stateService.setCurrentStep(this.currentStep);
    }
  }

  saveCurrentStep(): any {
    this.saving = true;

    const stepData = this.getStepData(this.currentStep);
    const request = {
      stepNumber: this.currentStep,
      data: stepData
    };

    return new Promise((resolve, reject) => {
      this.apiService.updateStep(this.submissionId, request).subscribe({
        next: (submission) => {
          this.stateService.setSubmission(submission);
          this.stateService.markStepComplete(this.currentStep);
          this.saving = false;
          resolve(submission);
        },
        error: (err) => {
          this.saving = false;
          reject(err);
        }
      });
    });
  }

  getStepData(step: number): any {
    const fields = this.getStepFields(step);
    const data: any = {};

    fields.forEach(field => {
      const value = this.form.get(field)?.value;
      if (value !== null && value !== '') {
        data[field] = value;
      }
    });

    return data;
  }

  submitFinal(): void {
    this.submitting = true;

    this.apiService.finalSubmit(this.submissionId).subscribe({
      next: (confirmation) => {
        this.submitting = false;
        this.router.navigate(['/confirmation'], {
          state: { confirmation }
        });
      },
      error: (err) => {
        console.error('Error submitting:', err);
        alert('Failed to submit application. Please ensure all steps are complete.');
        this.submitting = false;
      }
    });
  }

  getStepStatus(step: number): string {
    const submission = this.stateService.getSubmission();
    if (!submission?.stepStatus) return 'not-started';

    const status = submission.stepStatus[step];
    return status === 'COMPLETE' ? 'complete' : 'incomplete';
  }

  isStepAccessible(step: number): boolean {
    return step <= this.currentStep + 1;
  }

  onCoverageTypeChange(event: any, type: string): void {
    const currentTypes = this.form.get('coverageTypes')?.value || [];
    if (event.target.checked) {
      this.form.patchValue({
        coverageTypes: [...currentTypes, type]
      });
    } else {
      this.form.patchValue({
        coverageTypes: currentTypes.filter((t: string) => t !== type)
      });
    }
  }

  isCoverageTypeSelected(type: string): boolean {
    const types = this.form.get('coverageTypes')?.value || [];
    return types.includes(type);
  }
}
