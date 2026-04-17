import { TestBed } from '@angular/core/testing';
import { ComponentFixture } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { provideRouter, ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { TransactionFormComponent } from './transaction-form.component';
import { TransactionService } from '../../../core/services/transaction.service';

const mockTransaction = {
  id: '1',
  title: 'Lunch',
  amount: 12.5,
  type: 'EXPENSE' as const,
  category: 'Food',
  date: '2025-04-05',
  note: '',
  createdAt: '2025-04-05T10:00:00',
  updatedAt: '2025-04-05T10:00:00',
};

describe('TransactionFormComponent', () => {
  let fixture: ComponentFixture<TransactionFormComponent>;
  let component: TransactionFormComponent;
  let serviceSpy: jasmine.SpyObj<TransactionService>;

  function createComponent(paramId: string | null = null) {
    serviceSpy = jasmine.createSpyObj('TransactionService', ['getById', 'create', 'update']);
    serviceSpy.getById.and.returnValue(of({ data: mockTransaction }));
    serviceSpy.create.and.returnValue(of({ data: mockTransaction }));
    serviceSpy.update.and.returnValue(of({ data: mockTransaction }));

    TestBed.configureTestingModule({
      imports: [TransactionFormComponent, ReactiveFormsModule],
      providers: [
        provideRouter([]),
        { provide: TransactionService, useValue: serviceSpy },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => paramId } } },
        },
      ],
    });

    fixture = TestBed.createComponent(TransactionFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }

  it('form is invalid when required fields are empty', () => {
    createComponent();
    component.form.reset();
    expect(component.form.invalid).toBeTrue();
  });

  it('form is invalid when amount is 0', () => {
    createComponent();
    component.form.patchValue({ title: 'Test', amount: 0, type: 'EXPENSE', category: 'Food', date: '2025-04-05' });
    expect(component.form.invalid).toBeTrue();
  });

  it('form is invalid when amount is negative', () => {
    createComponent();
    component.form.patchValue({ title: 'Test', amount: -5, type: 'EXPENSE', category: 'Food', date: '2025-04-05' });
    expect(component.form.invalid).toBeTrue();
  });

  it('form is valid with all required fields filled', () => {
    createComponent();
    component.form.patchValue({ title: 'Test', amount: 10, type: 'EXPENSE', category: 'Food', date: '2025-04-05' });
    expect(component.form.valid).toBeTrue();
  });

  it('submitting valid form in Add mode calls create()', () => {
    createComponent();
    component.form.patchValue({ title: 'Test', amount: 10, type: 'EXPENSE', category: 'Food', date: '2025-04-05' });
    component.submit();
    expect(serviceSpy.create).toHaveBeenCalled();
  });

  it('submitting valid form in Edit mode calls update()', () => {
    createComponent('1');
    component.form.patchValue({ title: 'Test', amount: 10, type: 'EXPENSE', category: 'Food', date: '2025-04-05' });
    component.submit();
    expect(serviceSpy.update).toHaveBeenCalled();
  });

  it('pre-fills form fields in Edit mode', () => {
    createComponent('1');
    expect(component.form.value.title).toBe('Lunch');
    expect(component.form.value.amount).toBe(12.5);
  });
});
