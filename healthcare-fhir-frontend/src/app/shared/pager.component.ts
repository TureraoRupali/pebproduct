import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-pager',
  template: `
    <div class="pager">
      <button type="button" [disabled]="page() <= 0" (click)="pageChange.emit(page() - 1)">Previous</button>
      <span>Page {{ page() + 1 }} of {{ totalPages() || 1 }} · {{ total() }} total</span>
      <button type="button" [disabled]="page() + 1 >= (totalPages() || 1)" (click)="pageChange.emit(page() + 1)">Next</button>
    </div>
  `,
  styles: [`.pager { display: flex; gap: 0.75rem; align-items: center; margin-top: 0.75rem; }`]
})
export class PagerComponent {
  readonly page = input(0);
  readonly totalPages = input(0);
  readonly total = input(0);
  readonly pageChange = output<number>();
}
