import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { TransactionService } from '../../../core/services/transaction.service';
import {
  Transaction,
  TransactionListResponse,
} from '../../../core/models/transaction.model';
import { CurrencyMyrPipe } from '../../../shared/pipes/currency-myr.pipe';
import { SummaryCardComponent } from '../../../shared/components/summary-card/summary-card.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';
import { ExpenditureChartComponent } from '../expenditure-chart/expenditure-chart.component';

@Component({
  selector: 'app-transaction-list',
  standalone: true,
  imports: [
    RouterLink,
    CurrencyMyrPipe,
    SummaryCardComponent,
    ConfirmDialogComponent,
    ExpenditureChartComponent,
  ],
  templateUrl: './transaction-list.component.html',
})
export class TransactionListComponent implements OnInit {
  private readonly service = inject(TransactionService);
  private readonly router = inject(Router);

  summary = signal<TransactionListResponse | null>(null);
  loading = signal(true);
  deleteTarget = signal<Transaction | null>(null);

  ngOnInit(): void {
    this.loadTransactions();
  }

  loadTransactions(): void {
    this.loading.set(true);
    this.service.getAll().subscribe({
      next: res => {
        this.summary.set(res);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openDeleteDialog(t: Transaction, event: Event): void {
    event.stopPropagation();
    this.deleteTarget.set(t);
  }

  confirmDelete(): void {
    const target = this.deleteTarget();
    if (!target) return;
    this.service.delete(target.id).subscribe({
      next: () => {
        this.deleteTarget.set(null);
        this.loadTransactions();
      },
    });
  }

  cancelDelete(): void {
    this.deleteTarget.set(null);
  }

  navigateToDetail(id: string): void {
    this.router.navigate(['/transactions', id]);
  }
}
