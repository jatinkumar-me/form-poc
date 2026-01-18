// DEBUGGING VERSION - Replace your ProductSelectionComponent temporarily

import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { SubmissionStateService } from '../../services/submission-state.service';
import { Product } from '../../models/submission.model';

@Component({
  selector: 'app-product-selection',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container">
      <div class="product-selection-card">
        <h2>Select Your Insurance Product</h2>
        <p class="description">Choose the insurance product that best fits your needs</p>

        <!-- Loading State -->
        <div class="loading" *ngIf="loading">
          <div class="spinner"></div>
          <p>Loading products...</p>
        </div>

        <!-- Error State -->
        <div class="error-message" *ngIf="error && !loading">
          <p>{{ error }}</p>
          <button (click)="loadProducts()" class="btn-retry">Retry</button>
        </div>

        <!-- Products Grid -->
        <div class="products-grid" *ngIf="!loading && !error && products.length > 0">
          <div
            *ngFor="let product of products; let i = index"
            class="product-card"
            (click)="selectProduct(product)"
            [class.selected]="selectedProduct?.id === product.id">
            <div class="product-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <path d="M9 11l3 3L22 4" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
            <h3>{{ product.name || 'Unnamed Product' }}</h3>
            <p class="product-category">{{ formatCategory(product.category || '') }}</p>
            <p class="product-description">{{ product.description || 'No description' }}</p>
            <div class="select-indicator" *ngIf="selectedProduct?.id === product.id">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
              </svg>
            </div>
          </div>
        </div>

        <!-- No Products State -->
        <div class="loading" *ngIf="!loading && !error && products.length === 0">
          <p>No products available</p>
        </div>

        <!-- Actions -->
        <div class="actions" *ngIf="!loading && !error && products.length > 0">
          <button
            class="btn-primary"
            [disabled]="!selectedProduct || creating"
            (click)="startIntake()">
            {{ creating ? 'Creating...' : 'Start Application' }}
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 2rem 1rem;
    }

    .product-selection-card {
      background: white;
      border-radius: 12px;
      padding: 3rem;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    }

    h2 {
      text-align: center;
      color: #2d3748;
      font-size: 2rem;
      margin: 0 0 0.5rem;
    }

    .description {
      text-align: center;
      color: #718096;
      margin: 0 0 3rem;
      font-size: 1.1rem;
    }

    .products-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 1.5rem;
      margin-bottom: 2rem;
    }

    .product-card {
      position: relative;
      background: #f7fafc;
      border: 2px solid #e2e8f0;
      border-radius: 8px;
      padding: 2rem;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .product-card:hover {
      border-color: #667eea;
      transform: translateY(-4px);
      box-shadow: 0 8px 16px rgba(102, 126, 234, 0.2);
    }

    .product-card.selected {
      border-color: #667eea;
      background: #eef2ff;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    }

    .product-icon {
      width: 48px;
      height: 48px;
      margin-bottom: 1rem;
      color: #667eea;
    }

    .product-card h3 {
      color: #2d3748;
      font-size: 1.25rem;
      margin: 0 0 0.5rem;
      font-weight: 600;
    }

    .product-category {
      color: #667eea;
      font-size: 0.875rem;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      margin: 0 0 0.75rem;
    }

    .product-description {
      color: #718096;
      font-size: 0.95rem;
      margin: 0;
      line-height: 1.5;
    }

    .select-indicator {
      position: absolute;
      top: 1rem;
      right: 1rem;
      width: 32px;
      height: 32px;
      background: #667eea;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
    }

    .actions {
      display: flex;
      justify-content: center;
      margin-top: 2rem;
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border: none;
      padding: 1rem 3rem;
      font-size: 1.1rem;
      font-weight: 600;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .btn-primary:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 8px 16px rgba(102, 126, 234, 0.4);
    }

    .btn-primary:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    .loading, .error-message {
      text-align: center;
      padding: 3rem;
    }

    .spinner {
      width: 40px;
      height: 40px;
      border: 4px solid #e2e8f0;
      border-top-color: #667eea;
      border-radius: 50%;
      animation: spin 1s linear infinite;
      margin: 0 auto 1rem;
    }

    @keyframes spin {
      to { transform: rotate(360deg); }
    }

    .error-message p {
      color: #e53e3e;
      margin-bottom: 1rem;
    }

    .btn-retry {
      background: #e53e3e;
      color: white;
      border: none;
      padding: 0.75rem 2rem;
      border-radius: 6px;
      cursor: pointer;
      font-weight: 600;
    }

    .btn-retry:hover {
      background: #c53030;
    }
  `]
})
export class ProductSelectionComponent implements OnInit {
  products: Product[] = [];
  selectedProduct: Product | null = null;
  loading = false;
  creating = false;
  error: string | null = null;

  constructor(
    private apiService: ApiService,
    private stateService: SubmissionStateService,
    private router: Router,
    private cdr: ChangeDetectorRef // Add ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    console.log('ProductSelectionComponent initialized');
    this.loadProducts();
  }

  loadProducts(): void {
    console.log('loadProducts() called');
    this.loading = true;
    this.error = null;

    // Force change detection
    this.cdr.detectChanges();

    this.apiService.getProducts().subscribe({
      next: (products) => {
        console.log('Products received from API:', products);
        console.log('Number of products:', products?.length);
        console.log('First product:', products?.[0]);

        this.products = products || [];
        this.loading = false;

        // Force change detection
        this.cdr.detectChanges();

        console.log('Component state - loading:', this.loading, 'products:', this.products.length);
      },
      error: (err) => {
        console.error('Error loading products:', err);
        console.error('Error details:', {
          status: err.status,
          statusText: err.statusText,
          message: err.message,
          url: err.url
        });

        this.error = `Failed to load products. ${err.status ? 'Status: ' + err.status : 'Please check if the API server is running.'}`;
        this.loading = false;

        // Force change detection
        this.cdr.detectChanges();
      },
      complete: () => {
        console.log('Products observable completed');
      }
    });
  }

  selectProduct(product: Product): void {
    console.log('Product selected:', product);
    this.selectedProduct = product;
  }

  startIntake(): void {
    if (!this.selectedProduct) {
      console.warn('No product selected');
      return;
    }

    console.log('Starting intake for product:', this.selectedProduct);
    this.creating = true;

    const request = {
      productId: this.selectedProduct.id,
      brokerEmail: 'broker@example.com',
      brokerName: 'Demo Broker'
    };

    console.log('Creating submission with request:', request);

    this.apiService.createSubmission(request).subscribe({
      next: (submission) => {
        console.log('Submission created:', submission);
        this.stateService.setSelectedProduct(this.selectedProduct!);
        this.stateService.setSubmission(submission);
        this.stateService.setCurrentStep(1);
        this.creating = false;
        this.router.navigate(['/intake']);
      },
      error: (err) => {
        console.error('Error creating submission:', err);
        this.error = 'Failed to create submission. Please try again.';
        this.creating = false;
      }
    });
  }

  formatCategory(category: string): string {
    return category?.replace(/_/g, ' ') || '';
  }
}

// ===========================================
// ALSO CHECK: HttpClient Module Configuration
// ===========================================

// Make sure in your app.config.ts you have:
/*
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withFetch()) // Make sure this is here
  ]
};
*/

// ===========================================
// ALSO CHECK: API Service Base URL
// ===========================================

// In your api.service.ts, verify:
/*
@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private baseUrl = 'http://localhost:8080/api/v1'; // Check this URL

  constructor(private http: HttpClient) {
    console.log('ApiService initialized with baseUrl:', this.baseUrl);
  }

  getProducts(): Observable<Product[]> {
    const url = `${this.baseUrl}/reference/products`;
    console.log('Calling GET:', url);
    return this.http.get<Product[]>(url);
  }
}
*/
