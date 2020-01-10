import { Moment } from 'moment';
import { State } from 'app/shared/model/enumerations/state.model';
import { IHotel } from 'app/shared/model/hotel.model';
import { InvoicePrice } from 'app/shared/model/invoice-price.model';

export interface IInvoice {
  id?: number;
  invoiceDate?: Moment;
  invoiceState?: State;
  hotel?: IHotel;
  prices?: InvoicePrice[];
}

export class Invoice implements IInvoice {
  constructor(
    public id?: number,
    public invoiceDate?: Moment,
    public invoiceState?: State,
    public hotel?: IHotel,
    public prices?: InvoicePrice[]
  ) {}
}
