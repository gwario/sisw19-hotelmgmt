import { Component, OnDestroy, OnInit } from '@angular/core';

@Component({
  selector: 'jhi-invoice-print',
  templateUrl: './invoice-print.component.html',
  styleUrls: ['./invoice-print.component.scss']
})
export class InvoicePrintComponent implements OnInit, OnDestroy {
  public static inPrint: boolean;

  rooms = ['101', '102'];

  constructor() {
    InvoicePrintComponent.inPrint = true;
  }

  ngOnInit() {}

  ngOnDestroy(): void {
    InvoicePrintComponent.inPrint = false;
  }
}
