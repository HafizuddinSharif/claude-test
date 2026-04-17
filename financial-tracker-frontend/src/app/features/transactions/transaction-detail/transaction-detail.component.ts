import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink, Router } from '@angular/router';
import { TransactionService } from '../../../core/services/transaction.service';
import { Transaction } from '../../../core/models/transaction.model';
import { CurrencyMyrPipe } from '../../../shared/pipes/currency-myr.pipe';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-transaction-detail',
  standalone: true,
  imports: [RouterLink, CurrencyMyrPipe, ConfirmDialogComponent],
  templateUrl: './transaction-detail.component.html',
})
export class TransactionDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly service = inject(TransactionService);

  transaction = signal<Transaction | null>(null);
  loading = signal(true);
  notFound = signal(false);
  showDeleteDialog = signal(false);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.service.getById(id).subscribe({
      next: res => {
        this.transaction.set(res.data);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        if (err.status === 404) this.notFound.set(true);
      },
    });
  }

  formatDateTime(dt: string): string {
    return new Date(dt).toLocaleString('en-MY', {
      year: 'numeric', month: 'short', day: '2-digit',
      hour: '2-digit', minute: '2-digit',
    });
  }

  confirmDelete(): void {
    const t = this.transaction();
    if (!t) return;
    this.service.delete(t.id).subscribe({
      next: () => this.router.navigate(['/transactions']),
    });
  }
}
