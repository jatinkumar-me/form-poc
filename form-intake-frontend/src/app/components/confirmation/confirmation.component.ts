import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { SubmissionConfirmation } from '../../models/submission.model';

@Component({
  selector: 'app-confirmation',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container">
      <div class="confirmation-card">
        <div class="success-icon">
          <svg width="80" height="80" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/>
            <path d="M8 12l2 2 4-4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>

        <h1>Application Submitted Successfully!</h1>

        <div class="confirmation-details" *ngIf="confirmation">
          <div class="detail-item">
            <span class="detail-label">Reference Number:</span>
            <span class="detail-value reference-number">{{ confirmation.referenceNumber }}</span>
          </div>

          <div class="detail-item">
            <span class="detail-label">Submission ID:</span>
            <span class="detail-value">{{ confirmation.submissionId }}</span>
          </div>

          <div class="detail-item">
            <span class="detail-label">Status:</span>
            <span class="detail-value status">{{ confirmation.status }}</span>
          </div>

          <div class="detail-item">
            <span class="detail-label">Submitted At:</span>
            <span class="detail-value">{{ formatDate(confirmation.submittedAt) }}</span>
          </div>
        </div>

        <div class="message-box">
          <p>{{ confirmation?.message || 'Your application has been received and is now under review.' }}</p>
          <p class="next-steps">Our underwriting team will review your application and contact you within 2-3 business days.</p>
        </div>

        <div class="actions">
          <button class="btn-secondary" (click)="printConfirmation()">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M6 9V2h12v7" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M6 18H4a2 2 0 01-2-2v-5a2 2 0 012-2h16a2 2 0 012 2v5a2 2 0 01-2 2h-2" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M6 14h12v8H6z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            Print Confirmation
          </button>

          <button class="btn-primary" (click)="startNew()">
            Submit Another Application
          </button>
        </div>

        <div class="help-text">
          <p>Need assistance? Contact us at <a href="mailto:support@balavant.com">support@balavant.com</a></p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .container {
      max-width: 800px;
      margin: 0 auto;
      padding: 2rem 1rem;
    }

    .confirmation-card {
      background: white;
      border-radius: 12px;
      padding: 3rem;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      text-align: center;
    }

    .success-icon {
      width: 80px;
      height: 80px;
      margin: 0 auto 2rem;
      color: #48bb78;
      animation: scaleIn 0.5s ease;
    }

    @keyframes scaleIn {
      from {
        transform: scale(0);
        opacity: 0;
      }
      to {
        transform: scale(1);
        opacity: 1;
      }
    }

    h1 {
      color: #2d3748;
      font-size: 2rem;
      margin: 0 0 2rem;
      animation: fadeInUp 0.5s ease 0.2s both;
    }

    @keyframes fadeInUp {
      from {
        opacity: 0;
        transform: translateY(20px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    .confirmation-details {
      background: #f7fafc;
      border-radius: 8px;
      padding: 2rem;
      margin-bottom: 2rem;
      text-align: left;
      animation: fadeInUp 0.5s ease 0.3s both;
    }

    .detail-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem 0;
      border-bottom: 1px solid #e2e8f0;
    }

    .detail-item:last-child {
      border-bottom: none;
    }

    .detail-label {
      color: #718096;
      font-weight: 600;
      font-size: 0.95rem;
    }

    .detail-value {
      color: #2d3748;
      font-weight: 600;
      font-size: 1rem;
    }

    .reference-number {
      color: #667eea;
      font-size: 1.25rem;
      letter-spacing: 1px;
      font-family: monospace;
    }

    .status {
      display: inline-block;
      padding: 0.25rem 1rem;
      background: #48bb78;
      color: white;
      border-radius: 20px;
      font-size: 0.875rem;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    .message-box {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 2rem;
      border-radius: 8px;
      margin-bottom: 2rem;
      animation: fadeInUp 0.5s ease 0.4s both;
    }

    .message-box p {
      margin: 0 0 1rem;
      font-size: 1.05rem;
      line-height: 1.6;
    }

    .message-box p:last-child {
      margin-bottom: 0;
    }

    .next-steps {
      opacity: 0.9;
      font-size: 0.95rem;
    }

    .actions {
      display: flex;
      gap: 1rem;
      justify-content: center;
      margin-bottom: 2rem;
      animation: fadeInUp 0.5s ease 0.5s both;
    }

    .btn-primary, .btn-secondary {
      padding: 1rem 2rem;
      border: none;
      border-radius: 8px;
      font-size: 1rem;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s ease;
      display: inline-flex;
      align-items: center;
      gap: 0.5rem;
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .btn-primary:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 16px rgba(102, 126, 234, 0.4);
    }

    .btn-secondary {
      background: white;
      color: #667eea;
      border: 2px solid #667eea;
    }

    .btn-secondary:hover {
      background: #667eea;
      color: white;
    }

    .help-text {
      color: #718096;
      font-size: 0.95rem;
      animation: fadeInUp 0.5s ease 0.6s both;
    }

    .help-text p {
      margin: 0;
    }

    .help-text a {
      color: #667eea;
      text-decoration: none;
      font-weight: 600;
    }

    .help-text a:hover {
      text-decoration: underline;
    }

    @media (max-width: 640px) {
      .confirmation-card {
        padding: 2rem 1.5rem;
      }

      h1 {
        font-size: 1.5rem;
      }

      .actions {
        flex-direction: column;
      }

      .btn-primary, .btn-secondary {
        width: 100%;
        justify-content: center;
      }

      .detail-item {
        flex-direction: column;
        align-items: flex-start;
        gap: 0.5rem;
      }
    }
  `]
})
export class ConfirmationComponent implements OnInit {
  confirmation: SubmissionConfirmation | null = null;

  constructor(private router: Router) {
    const navigation = this.router.getCurrentNavigation();
    if (navigation?.extras.state) {
      this.confirmation = navigation.extras.state['confirmation'];
    }
  }

  ngOnInit(): void {
    if (!this.confirmation) {
      // Redirect if no confirmation data
      this.router.navigate(['/']);
    }
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  printConfirmation(): void {
    window.print();
  }

  startNew(): void {
    this.router.navigate(['/']);
  }
}
