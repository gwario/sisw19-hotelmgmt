import { Moment } from 'moment';
import { State } from 'app/shared/model/enumerations/state.model';
import { IHotel } from 'app/shared/model/hotel.model';

export interface IInvoice {
  id?: number;
  invoiceDate?: Moment;
  invoiceState?: State;
  hotel?: IHotel;
}

export class Invoice implements IInvoice {
  constructor(public id?: number, public invoiceDate?: Moment, public invoiceState?: State, public hotel?: IHotel) {}
}
