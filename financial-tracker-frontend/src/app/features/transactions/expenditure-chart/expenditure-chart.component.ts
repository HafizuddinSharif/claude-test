import {
  Component,
  Input,
  OnChanges,
  SimpleChanges,
  ElementRef,
  ViewChild,
  AfterViewInit,
  OnDestroy,
} from '@angular/core';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { DailyExpenditure } from '../../../core/models/transaction.model';

Chart.register(...registerables);

@Component({
  selector: 'app-expenditure-chart',
  standalone: true,
  template: `
    @if (data.length === 0) {
      <div class="bg-white rounded-lg shadow p-6 text-center text-gray-400">
        No expenditure data to display
      </div>
    } @else {
      <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-base font-semibold text-gray-700 mb-4">Daily Income &amp; Expense</h3>
        <div class="relative w-full" style="height:300px">
          <canvas #chartCanvas></canvas>
        </div>
      </div>
    }
  `,
})
export class ExpenditureChartComponent implements OnChanges, AfterViewInit, OnDestroy {
  @Input() data: DailyExpenditure[] = [];
  @ViewChild('chartCanvas') chartCanvas!: ElementRef<HTMLCanvasElement>;

  private chart: Chart | null = null;
  private viewReady = false;

  ngAfterViewInit(): void {
    this.viewReady = true;
    if (this.data.length > 0) {
      this.renderChart();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['data'] && this.viewReady) {
      this.renderChart();
    }
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }

  private renderChart(): void {
    if (!this.chartCanvas || this.data.length === 0) return;

    this.chart?.destroy();

    const labels = this.data.map(d => {
      const [, month, day] = d.date.split('-');
      const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
      return `${day} ${months[parseInt(month) - 1]}`;
    });

    const config: ChartConfiguration = {
      type: 'bar',
      data: {
        labels,
        datasets: [
          {
            label: 'Expense',
            data: this.data.map(d => d.totalExpense),
            backgroundColor: 'rgba(239, 68, 68, 0.7)',
            borderColor: 'rgb(239, 68, 68)',
            borderWidth: 1,
          },
          {
            label: 'Income',
            data: this.data.map(d => d.totalIncome),
            backgroundColor: 'rgba(34, 197, 94, 0.7)',
            borderColor: 'rgb(34, 197, 94)',
            borderWidth: 1,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'top' },
          tooltip: {
            callbacks: {
              label: ctx => `${ctx.dataset.label}: RM ${(ctx.parsed.y as number).toFixed(2)}`,
            },
          },
        },
        scales: {
          x: { title: { display: true, text: 'Date' } },
          y: { title: { display: true, text: 'Amount (MYR)' }, beginAtZero: true },
        },
      },
    };

    this.chart = new Chart(this.chartCanvas.nativeElement, config);
  }
}
