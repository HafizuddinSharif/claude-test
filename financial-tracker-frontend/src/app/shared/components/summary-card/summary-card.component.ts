import { Component, Input } from '@angular/core';
import { CurrencyMyrPipe } from '../../pipes/currency-myr.pipe';

@Component({
  selector: 'app-summary-card',
  standalone: true,
  imports: [CurrencyMyrPipe],
  template: `
    <div class="bg-white rounded-lg shadow p-5 border-l-4" [class]="borderClass">
      <p class="text-sm font-medium text-gray-500">{{ label }}</p>
      <p class="text-2xl font-bold mt-1" [class]="valueClass">{{ value | currencyMyr }}</p>
    </div>
  `,
})
export class SummaryCardComponent {
  @Input() label = '';
  @Input() value = 0;
  @Input() type: 'balance' | 'income' | 'expense' = 'balance';

  get borderClass(): string {
    return {
      balance: 'border-blue-500',
      income: 'border-green-500',
      expense: 'border-red-500',
    }[this.type];
  }

  get valueClass(): string {
    return {
      balance: 'text-blue-700',
      income: 'text-green-700',
      expense: 'text-red-700',
    }[this.type];
  }
}
