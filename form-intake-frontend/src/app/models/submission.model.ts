export interface Product {
  id: string;
  name: string;
  category: string;
  description: string;
}

export interface ReferenceItem {
  code: string;
  label: string;
  value: string;
}

export interface SubmissionCreateRequest {
  productId: string;
  brokerEmail: string;
  brokerName: string;
}

export interface StepUpdateRequest {
  stepNumber: number;
  data: any;
}

export interface SubmissionResponse {
  id: string;
  productId: string;
  brokerEmail: string;
  brokerName: string;
  status: string;

  // Step 1: Policy Information
  policyNumber?: string;
  effectiveDate?: string;
  expirationDate?: string;

  // Step 2: Insured Details
  insuredName?: string;
  businessDescription?: string;
  address?: string;
  city?: string;
  state?: string;
  zip?: string;
  dotMcNumber?: string;
  contactPerson?: string;
  phone?: string;
  email?: string;

  // Step 3: Coverage Details
  coverageTypes?: string[];
  limitPerVehicle?: string;
  limitPerOccurrence?: string;
  apdPhysicalDamageLimit?: string;
  limitPerItem?: string;
  deductible?: string;

  // Step 4: Risk Information
  radiusOfOperation?: number;
  commoditiesHauled?: string;
  securityMeasures?: string;
  garagingState?: string;
  primaryGaragingZip?: string;
  maintenanceProgramDocumented?: string;
  storageLocationSecurity?: string;
  territoryOfUse?: string;
  formalRecallPlan?: string;
  qualityCertifications?: string;

  // Step 5: Exposure Data
  vehicleSchedule?: string;
  equipmentSchedule?: string;
  annualSalesRevenue?: number;
  productTypes?: string;
  distributionChannels?: string;

  // Metadata
  stepStatus?: { [key: number]: string };
  createdAt?: string;
  updatedAt?: string;
  submittedAt?: string;
  referenceNumber?: string;
}

export interface ValidationResult {
  valid: boolean;
  errors: FieldError[];
  message?: string;
}

export interface FieldError {
  field: string;
  message: string;
  code: string;
}

export interface SubmissionConfirmation {
  submissionId: string;
  referenceNumber: string;
  status: string;
  submittedAt: string;
  message: string;
}

export interface FormStep {
  number: number;
  title: string;
  status: 'complete' | 'incomplete' | 'not_started';
}

// Product-specific field configurations
export interface ProductConfig {
  id: string;
  name: string;
  steps: StepConfig[];
}

export interface StepConfig {
  stepNumber: number;
  fields: string[];
  requiredFields: string[];
}

export const PRODUCT_CONFIGS: { [key: string]: ProductConfig } = {
  'timby-mtc-monoline': {
    id: 'timby-mtc-monoline',
    name: 'Timby — MTC Monoline (Admitted)',
    steps: [
      {
        stepNumber: 2,
        fields: ['insuredName', 'address', 'city', 'state', 'zip', 'dotMcNumber', 'contactPerson', 'phone', 'email'],
        requiredFields: ['insuredName', 'address', 'city', 'state', 'zip', 'dotMcNumber', 'contactPerson', 'phone', 'email']
      },
      {
        stepNumber: 3,
        fields: ['coverageTypes', 'limitPerVehicle', 'limitPerOccurrence', 'deductible'],
        requiredFields: ['coverageTypes', 'limitPerVehicle', 'limitPerOccurrence', 'deductible']
      },
      {
        stepNumber: 4,
        fields: ['radiusOfOperation', 'commoditiesHauled', 'securityMeasures'],
        requiredFields: ['radiusOfOperation', 'commoditiesHauled', 'securityMeasures']
      },
      {
        stepNumber: 5,
        fields: ['vehicleSchedule'],
        requiredFields: ['vehicleSchedule']
      }
    ]
  },
  'timby-mtc-combo': {
    id: 'timby-mtc-combo',
    name: 'Timby — MTC + Commercial Auto APD (Combo)',
    steps: [
      {
        stepNumber: 2,
        fields: ['insuredName', 'address', 'city', 'state', 'zip', 'dotMcNumber', 'contactPerson', 'phone', 'email'],
        requiredFields: ['insuredName', 'address', 'city', 'state', 'zip', 'dotMcNumber', 'contactPerson', 'phone', 'email']
      },
      {
        stepNumber: 3,
        fields: ['coverageTypes', 'limitPerVehicle', 'apdPhysicalDamageLimit', 'deductible'],
        requiredFields: ['coverageTypes', 'limitPerVehicle', 'apdPhysicalDamageLimit', 'deductible']
      },
      {
        stepNumber: 4,
        fields: ['garagingState', 'primaryGaragingZip', 'maintenanceProgramDocumented'],
        requiredFields: ['garagingState', 'primaryGaragingZip', 'maintenanceProgramDocumented']
      },
      {
        stepNumber: 5,
        fields: ['vehicleSchedule'],
        requiredFields: ['vehicleSchedule']
      }
    ]
  },
  'timby-contractors-equipment': {
    id: 'timby-contractors-equipment',
    name: 'Timby — Contractors Equipment',
    steps: [
      {
        stepNumber: 2,
        fields: ['insuredName', 'address', 'city', 'state', 'zip', 'contactPerson', 'phone', 'email'],
        requiredFields: ['insuredName', 'address', 'city', 'state', 'zip', 'contactPerson', 'phone', 'email']
      },
      {
        stepNumber: 3,
        fields: ['coverageTypes', 'limitPerItem', 'deductible'],
        requiredFields: ['coverageTypes', 'limitPerItem', 'deductible']
      },
      {
        stepNumber: 4,
        fields: ['storageLocationSecurity', 'territoryOfUse'],
        requiredFields: ['storageLocationSecurity', 'territoryOfUse']
      },
      {
        stepNumber: 5,
        fields: ['equipmentSchedule'],
        requiredFields: ['equipmentSchedule']
      }
    ]
  },
  'denovo-gl-product-recall': {
    id: 'denovo-gl-product-recall',
    name: 'De Novo — GL: Product Recall',
    steps: [
      {
        stepNumber: 2,
        fields: ['businessDescription', 'insuredName', 'address', 'city', 'state', 'zip', 'contactPerson', 'phone', 'email'],
        requiredFields: ['businessDescription', 'insuredName', 'address', 'city', 'state', 'zip', 'contactPerson', 'phone', 'email']
      },
      {
        stepNumber: 3,
        fields: ['coverageTypes', 'limitPerOccurrence', 'deductible'],
        requiredFields: ['coverageTypes', 'limitPerOccurrence', 'deductible']
      },
      {
        stepNumber: 4,
        fields: ['formalRecallPlan', 'qualityCertifications'],
        requiredFields: ['formalRecallPlan', 'qualityCertifications']
      },
      {
        stepNumber: 5,
        fields: ['annualSalesRevenue', 'productTypes', 'distributionChannels'],
        requiredFields: ['annualSalesRevenue', 'productTypes', 'distributionChannels']
      }
    ]
  }
};
