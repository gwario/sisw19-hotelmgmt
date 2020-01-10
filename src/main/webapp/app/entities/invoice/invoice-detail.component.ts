import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IBooking } from 'app/shared/model/booking.model';
import { IInvoice, Invoice } from 'app/shared/model/invoice.model';

@Component({
  selector: 'jhi-invoice-detail',
  templateUrl: './invoice-detail.component.html',
  styleUrls: ['./invoice-detail.component.scss']
})
export class InvoiceDetailComponent implements OnInit {
  booking: IBooking;
  invoiceId: string;
  invoice: IInvoice;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit() {
    this.activatedRoute.data.subscribe(({ booking }) => {
      this.booking = booking;
      this.activatedRoute.paramMap.subscribe(params => {
        this.invoiceId = params.get('id');
        this.invoice = this.booking.invoices.filter(invoice => invoice.id.toString() === this.invoiceId).pop();
      });
    });
  }

  previousState() {
    window.history.back();
  }

  getLastInvoice(invoices: Invoice[]): Invoice {
    return invoices[invoices.length - 1];
  }
}
