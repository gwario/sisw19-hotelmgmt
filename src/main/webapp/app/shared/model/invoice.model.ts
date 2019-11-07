import { Moment } from 'moment';
import { State } from 'app/shared/model/enumerations/state.model';

export interface IInvoice {
  id?: number;
  invoiceDate?: Moment;
  invoiceState?: State;
  bookingId?: number;
  hotelId?: number;
}

export class Invoice implements IInvoice {
  constructor(
    public id?: number,
    public invoiceDate?: Moment,
    public invoiceState?: State,
    public bookingId?: number,
    public hotelId?: number
  ) {}
}
