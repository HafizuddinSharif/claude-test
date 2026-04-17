import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { TransactionService } from '../../../core/services/transaction.service';
import { CATEGORIES } from '../../../core/models/transaction.model';

@Component({
  selector: 'app-transaction-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './transaction-form.component.html',
})
export class TransactionFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(TransactionService);

  form!: FormGroup;
  isEditMode = signal(false);
  editId = signal<string | null>(null);
  notFound = signal(false);
  submitting = signal(false);
  serverErrors = signal<Record<string, string>>({});

  readonly categories = CATEGORIES;
  readonly today = new Date().toISOString().split('T')[0];

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    this.isEditMode.set(!!id);
    this.editId.set(id);

    this.form = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(100)]],
      amount: [null, [Validators.required, Validators.min(0.01)]],
      type: ['EXPENSE', Validators.required],
      category: ['', Validators.required],
      date: [this.today, Validators.required],
      note: ['', Validators.maxLength(500)],
    });

    if (id) {
      this.service.getById(id).subscribe({
        next: res => this.form.patchValue(res.data),
        error: () => this.notFound.set(true),
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.serverErrors.set({});

    const payload = this.form.value;
    const id = this.editId();

    const request$ = id
      ? this.service.update(id, payload)
      : this.service.create(payload);

    request$.subscribe({
      next: res => {
        this.submitting.set(false);
        const destination = id ? `/transactions/${id}` : '/transactions';
        this.router.navigate([destination]);
      },
      error: err => {
        this.submitting.set(false);
        if (err.status === 400 && err.error?.details) {
          this.serverErrors.set(err.error.details);
        }
      },
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.form.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }

  getError(field: string): string {
    const ctrl = this.form.get(field);
    if (!ctrl?.errors) return '';
    if (ctrl.errors['required']) return `${field} is required`;
    if (ctrl.errors['maxlength']) return `${field} is too long`;
    if (ctrl.errors['min']) return 'Amount must be greater than 0';
    return this.serverErrors()[field] ?? '';
  }
}
