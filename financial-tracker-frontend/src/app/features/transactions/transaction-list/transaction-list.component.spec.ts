import { TestBed, ComponentFixture } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { TransactionListComponent } from './transaction-list.component';
import { TransactionService } from '../../../core/services/transaction.service';

const mockSummary = {
  data: [
    {
      id: '1', title: 'Lunch', amount: 12.5, type: 'EXPENSE' as const,
      category: 'Food', date: '2025-04-05', createdAt: '', updatedAt: '',
    },
  ],
  total: 1,
  totalIncome: 0,
  totalExpense: 12.5,
  balance: -12.5,
  dailyExpenditure: [{ date: '2025-04-05', totalExpense: 12.5, totalIncome: 0 }],
};

const mockEmptySummary = {
  data: [], total: 0, totalIncome: 0, totalExpense: 0, balance: 0, dailyExpenditure: [],
};

describe('TransactionListComponent', () => {
  let fixture: ComponentFixture<TransactionListComponent>;
  let component: TransactionListComponent;
  let serviceSpy: jasmine.SpyObj<TransactionService>;

  function createComponent(summary = mockSummary) {
    serviceSpy = jasmine.createSpyObj('TransactionService', ['getAll', 'delete']);
    serviceSpy.getAll.and.returnValue(of(summary));
    serviceSpy.delete.and.returnValue(of(undefined));

    TestBed.configureTestingModule({
      imports: [TransactionListComponent],
      providers: [
        provideRouter([]),
        { provide: TransactionService, useValue: serviceSpy },
      ],
    });

    fixture = TestBed.createComponent(TransactionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }

  it('displays list of transactions on load', () => {
    createComponent();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Lunch');
  });

  it('shows empty state when transaction list is empty', () => {
    createComponent(mockEmptySummary);
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('No transactions yet');
  });

  it('navigates to detail view on row click', () => {
    createComponent();
    const navigateSpy = spyOn(component['router'], 'navigate');
    component.navigateToDetail('1');
    expect(navigateSpy).toHaveBeenCalledWith(['/transactions', '1']);
  });

  it('opens confirmation dialog on delete click', () => {
    createComponent();
    const t = mockSummary.data[0];
    component.openDeleteDialog(t, new MouseEvent('click'));
    expect(component.deleteTarget()).toEqual(t);
  });

  it('renders the ExpenditureChartComponent', () => {
    createComponent();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-expenditure-chart')).toBeTruthy();
  });
});
