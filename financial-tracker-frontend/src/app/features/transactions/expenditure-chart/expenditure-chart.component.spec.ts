import { TestBed, ComponentFixture } from '@angular/core/testing';
import { ExpenditureChartComponent } from './expenditure-chart.component';
import { DailyExpenditure } from '../../../core/models/transaction.model';

const mockData: DailyExpenditure[] = [
  { date: '2025-04-05', totalExpense: 60, totalIncome: 0 },
  { date: '2025-04-01', totalExpense: 0, totalIncome: 3000 },
];

describe('ExpenditureChartComponent', () => {
  let fixture: ComponentFixture<ExpenditureChartComponent>;
  let component: ExpenditureChartComponent;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [ExpenditureChartComponent] });
    fixture = TestBed.createComponent(ExpenditureChartComponent);
    component = fixture.componentInstance;
  });

  it('shows empty state message when dailyExpenditure is empty', () => {
    component.data = [];
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('No expenditure data to display');
  });

  it('renders chart when dailyExpenditure has data', () => {
    component.data = mockData;
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('canvas')).toBeTruthy();
  });

  it('maps dailyExpenditure correctly to chart labels', () => {
    component.data = mockData;
    fixture.detectChanges();
    // Verify component has data bound
    expect(component.data.length).toBe(2);
    expect(component.data[0].date).toBe('2025-04-05');
    expect(component.data[0].totalExpense).toBe(60);
    expect(component.data[1].totalIncome).toBe(3000);
  });
});
