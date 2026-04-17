import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { TransactionService } from './transaction.service';

const BASE = 'http://localhost:8080/api/v1/transactions';

describe('TransactionService', () => {
  let service: TransactionService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TransactionService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TransactionService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getAll() makes GET request to /api/v1/transactions', () => {
    service.getAll().subscribe();
    const req = http.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush({ data: [], total: 0, totalIncome: 0, totalExpense: 0, balance: 0, dailyExpenditure: [] });
  });

  it('getById(id) makes GET request to correct URL', () => {
    service.getById('abc-123').subscribe();
    const req = http.expectOne(`${BASE}/abc-123`);
    expect(req.request.method).toBe('GET');
    req.flush({ data: {} });
  });

  it('create(payload) makes POST request with correct body', () => {
    const payload = { title: 'Lunch', amount: 12.5, type: 'EXPENSE' as const, category: 'Food', date: '2025-04-05' };
    service.create(payload).subscribe();
    const req = http.expectOne(BASE);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(payload);
    req.flush({ data: {} });
  });

  it('update(id, payload) makes PUT request with correct body', () => {
    const payload = { title: 'Lunch', amount: 12.5, type: 'EXPENSE' as const, category: 'Food', date: '2025-04-05' };
    service.update('abc-123', payload).subscribe();
    const req = http.expectOne(`${BASE}/abc-123`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(payload);
    req.flush({ data: {} });
  });

  it('delete(id) makes DELETE request to correct URL', () => {
    service.delete('abc-123').subscribe();
    const req = http.expectOne(`${BASE}/abc-123`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
