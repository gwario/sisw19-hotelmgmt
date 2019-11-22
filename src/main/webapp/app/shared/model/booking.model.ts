import { Moment } from 'moment';
import { IInvoice } from 'app/shared/model/invoice.model';
import { ICustomer } from 'app/shared/model/customer.model';
import { IRoom } from 'app/shared/model/room.model';
import { State } from 'app/shared/model/enumerations/state.model';

export interface IBooking {
  id?: number;
  discountPercent?: number;
  price?: number;
  startDate?: Moment;
  endDate?: Moment;
  durationNights?: number;
  cancellationNoticeNights?: number;
  bookingState?: State;
  invoices?: IInvoice[];
  customers?: ICustomer[];
  rooms?: IRoom[];
}

export class Booking implements IBooking {
  constructor(
    public id?: number,
    public discountPercent?: number,
    public price?: number,
    public startDate?: Moment,
    public endDate?: Moment,
    public durationNights?: number,
    public cancellationNoticeNights?: number,
    public bookingState?: State,
    public invoices?: IInvoice[],
    public customers?: ICustomer[],
    public rooms?: IRoom[]
  ) {}
}
