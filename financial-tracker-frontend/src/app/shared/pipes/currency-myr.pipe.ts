import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'currencyMyr', standalone: true })
export class CurrencyMyrPipe implements PipeTransform {
  transform(value: number): string {
    return `RM ${value.toFixed(2)}`;
  }
}
