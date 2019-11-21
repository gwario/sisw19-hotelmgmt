import { Component, OnInit } from '@angular/core';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { HttpResponse, HttpErrorResponse } from '@angular/common/http';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import * as moment from 'moment';
import { DATE_TIME_FORMAT } from 'app/shared/constants/input.constants';
import { JhiAlertService } from 'ng-jhipster';
import { IBooking, Booking } from 'app/shared/model/booking.model';
import { BookingService } from './booking.service';
import { ICustomer } from 'app/shared/model/customer.model';
import { CustomerService } from 'app/entities/customer/customer.service';
import { IRoom } from 'app/shared/model/room.model';
import { RoomService } from 'app/entities/room/room.service';
import { State } from 'app/shared/model/enumerations/state.model';
import { type } from 'os';

@Component({
  selector: 'jhi-booking-update',
  templateUrl: './booking-update.component.html'
})
export class BookingUpdateComponent implements OnInit {
  isSaving: boolean;

  customers: ICustomer[];

  rooms: IRoom[];

  editForm = this.fb.group({
    id: [],
    discountPercent: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    price: [null, [Validators.required, Validators.min(0)]],
    startDate: [null, [Validators.required]],
    endDate: [null, [Validators.required]],
    durationNights: [null],
    cancellationNoticeNights: [7, [Validators.required, Validators.min(0)]],
    bookingState: [State.ACTIVE],
    customers: [[], [Validators.minLength(1)]],
    rooms: [],
    roomId: []
  });

  constructor(
    protected jhiAlertService: JhiAlertService,
    protected bookingService: BookingService,
    protected customerService: CustomerService,
    protected roomService: RoomService,
    protected activatedRoute: ActivatedRoute,
    private fb: FormBuilder
  ) {}

  ngOnInit() {
    this.isSaving = false;
    this.activatedRoute.data.subscribe(({ booking }) => {
      this.updateForm(booking);
    });
    this.customerService
      .query()
      .pipe(
        filter((mayBeOk: HttpResponse<ICustomer[]>) => mayBeOk.ok),
        map((response: HttpResponse<ICustomer[]>) => response.body)
      )
      .subscribe((res: ICustomer[]) => (this.customers = res), (res: HttpErrorResponse) => this.onError(res.message));
    this.roomService
      .query()
      .pipe(
        filter((mayBeOk: HttpResponse<IRoom[]>) => mayBeOk.ok),
        map((response: HttpResponse<IRoom[]>) => response.body)
      )
      .subscribe((res: IRoom[]) => (this.rooms = res), (res: HttpErrorResponse) => this.onError(res.message));
  }

  updateForm(booking: IBooking) {
    this.editForm.patchValue({
      id: booking.id,
      discountPercent: booking.discountPercent,
      price: booking.price,
      startDate: booking.startDate != null ? booking.startDate.format(DATE_TIME_FORMAT) : null,
      endDate: booking.endDate != null ? booking.endDate.format(DATE_TIME_FORMAT) : null,
      cancellationNoticeNights: booking.cancellationNoticeNights,
      durationNights: booking.durationNights,
      bookingState: booking.bookingState,
      customers: booking.customers,
      rooms: booking.rooms,
      roomId: booking.rooms[0].id
    });
  }

  previousState() {
    window.history.back();
  }

  save() {
    this.isSaving = true;
    const booking = this.createFromForm();
    if (booking.id) {
      this.subscribeToSaveResponse(this.bookingService.update(booking));
    } else {
      this.subscribeToSaveResponse(this.bookingService.create(booking));
    }
  }

  private createFromForm(): IBooking {
    return {
      ...new Booking(),
      id: this.editForm.get(['id']).value,
      discountPercent: this.editForm.get(['discountPercent']).value,
      price: this.editForm.get(['price']).value,
      startDate:
        this.editForm.get(['startDate']).value != null ? moment(this.editForm.get(['startDate']).value, DATE_TIME_FORMAT) : undefined,
      endDate: this.editForm.get(['endDate']).value != null ? moment(this.editForm.get(['endDate']).value, DATE_TIME_FORMAT) : undefined,
      cancellationNoticeNights: this.editForm.get(['cancellationNoticeNights']).value,
      bookingState: this.editForm.get(['bookingState']).value,
      customers: this.editForm.get(['customers']).value,
      rooms: [{ id: this.editForm.get(['roomId']).value }]
    };
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IBooking>>) {
    result.subscribe(() => this.onSaveSuccess(), () => this.onSaveError());
  }

  protected onSaveSuccess() {
    this.isSaving = false;
    this.previousState();
  }

  protected onSaveError() {
    this.isSaving = false;
  }

  protected onError(errorMessage: string) {
    this.jhiAlertService.error(errorMessage, null, null);
  }

  trackCustomerById(index: number, item: ICustomer) {
    return item.id;
  }

  trackRoomById(index: number, item: IRoom) {
    return item.id;
  }

  getSelected(selectedVals: any[], option: any) {
    if (selectedVals) {
      for (let i = 0; i < selectedVals.length; i++) {
        if (option.id === selectedVals[i].id) {
          return selectedVals[i];
        }
      }
    }
    return option;
  }

  updateCapacityValidators(roomId) {
    const selectedRoom: number = parseInt(roomId, 10);
    const customerControl = this.editForm.controls['customers'];

    customerControl.clearValidators();
    customerControl.setValidators([
      Validators.minLength(1),
      Validators.maxLength(this.rooms.filter(room => room.id === selectedRoom).pop().maxCapacity)
    ]);
  }
}
