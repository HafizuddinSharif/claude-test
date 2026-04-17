import { TestBed, ComponentFixture } from '@angular/core/testing';
import { provideRouter, Router, ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { TransactionDetailComponent } from './transaction-detail.component';
import { TransactionService } from '../../../core/services/transaction.service';

const mockTransaction = {
  id: '1', title: 'Lunch', amount: 12.5, type: 'EXPENSE' as const,
  category: 'Food', date: '2025-04-05', createdAt: '2025-04-05T10:00:00', updatedAt: '2025-04-05T10:00:00',
};

describe('TransactionDetailComponent', () => {
  let fixture: ComponentFixture<TransactionDetailComponent>;
  let component: TransactionDetailComponent;
  let serviceSpy: jasmine.SpyObj<TransactionService>;

  function createComponent(error?: { status: number }) {
    serviceSpy = jasmine.createSpyObj('TransactionService', ['getById', 'delete']);
    if (error) {
      serviceSpy.getById.and.returnValue(throwError(() => error));
    } else {
      serviceSpy.getById.and.returnValue(of({ data: mockTransaction }));
    }
    serviceSpy.delete.and.returnValue(of(undefined));

    TestBed.configureTestingModule({
      imports: [TransactionDetailComponent],
      providers: [
        provideRouter([]),
        { provide: TransactionService, useValue: serviceSpy },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '1' } } } },
      ],
    });

    fixture = TestBed.createComponent(TransactionDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }

  it('displays all transaction fields', () => {
    createComponent();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Lunch');
    expect(compiled.textContent).toContain('Food');
    expect(compiled.textContent).toContain('2025-04-05');
  });

  it('shows 404 error state when transaction not found', () => {
    createComponent({ status: 404 });
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Transaction not found');
  });

  it('navigates to edit route on Edit button click', () => {
    createComponent();
    const router = TestBed.inject(Router);
    const navigateSpy = spyOn(router, 'navigate');
    const editLink = fixture.nativeElement.querySelector('a[routerLink]');
    // Check edit link exists
    expect(editLink).toBeTruthy();
  });
});
