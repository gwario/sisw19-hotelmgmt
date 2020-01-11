import { Component, OnInit } from '@angular/core';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { HttpErrorResponse, HttpResponse } from '@angular/common/http';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import * as moment from 'moment';
import { DATE_TIME_FORMAT } from 'app/shared/constants/input.constants';
import { JhiAlertService } from 'ng-jhipster';
import { Booking, IBooking } from 'app/shared/model/booking.model';
import { BookingService } from './booking.service';
import { ICustomer } from 'app/shared/model/customer.model';
import { CustomerService } from 'app/entities/customer/customer.service';
import { IRoom, Room } from 'app/shared/model/room.model';
import { RoomService } from 'app/entities/room/room.service';
import { State } from 'app/shared/model/enumerations/state.model';
import { IRoomOccupancy, RoomOccupancy } from 'app/shared/model/room-occupancy.model';

@Component({
  selector: 'jhi-booking-update',
  templateUrl: './booking-update.component.html'
})
export class BookingUpdateComponent implements OnInit {
  isSaving: boolean;

  // used to populate dropdowns
  customers: ICustomer[];
  availableRooms: IRoom[];
  events: String[];

  roomOccupancies: IRoomOccupancy[] = [];
  noRoom: IRoom = new Room(-1);
  roomToAdd: IRoom = this.noRoom;

  editForm = this.fb.group({
    id: [],
    discountPercent: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    price: [0, [Validators.required, Validators.min(0)]],
    startDate: [null, [Validators.required]],
    endDate: [null, [Validators.required]],
    durationNights: [null],
    cancellationNoticeNights: [7, [Validators.required, Validators.min(0)]],
    bookingState: [State.ACTIVE],
    event: [null],
    customerId: [null, [Validators.required]],
    occupancyNumberAdults: [1, [Validators.required, Validators.min(1), Validators.max(3)]],
    occupancyNumberChildren: [0, [Validators.required, Validators.min(0), Validators.max(2)]],
    roomToAdd: []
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
      .subscribe((res: IRoom[]) => (this.availableRooms = res), (res: HttpErrorResponse) => this.onError(res.message));
    this.bookingService
      .getEvents()
      .pipe(
        filter((mayBeOk: HttpResponse<String[]>) => mayBeOk.ok),
        map((response: HttpResponse<String[]>) => response.body)
      )
      .subscribe((res: String[]) => (this.events = res), (res: HttpErrorResponse) => this.onError(res.message));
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
      event: booking.event,
      customer: booking.customer,
      customerId: booking.customer.id
    });
    this.roomOccupancies = booking.rooms;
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
      price: 0,
      startDate:
        this.editForm.get(['startDate']).value != null ? moment(this.editForm.get(['startDate']).value, DATE_TIME_FORMAT) : undefined,
      endDate: this.editForm.get(['endDate']).value != null ? moment(this.editForm.get(['endDate']).value, DATE_TIME_FORMAT) : undefined,
      cancellationNoticeNights: this.editForm.get(['cancellationNoticeNights']).value,
      bookingState: this.editForm.get(['bookingState']).value,
      event: this.editForm.get(['event']).value,
      customer: { id: this.editForm.get(['customerId']).value },
      rooms: this.roomOccupancies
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

  onAddRoom(room: IRoom) {
    if (!room || room === this.noRoom) return;
    this.roomToAdd = this.noRoom;
    this.roomOccupancies.push(new RoomOccupancy(null, 1, 0, room));
    this.updatePricePreview();
  }

  onChangeOccupancy() {
    if (this.editForm.valid && this.roomOccupancies.length > 0) {
      this.updatePricePreview();
    }
  }

  onRemoveOccupancy(occupancy: IRoomOccupancy) {
    const index = this.roomOccupancies.indexOf(occupancy, 0);
    if (index > -1) {
      this.roomOccupancies.splice(index, 1);
      this.updatePricePreview();
    }
  }

  isOccupied(room: IRoom): boolean {
    return this.roomOccupancies.filter(r => r.room.id === room.id).length > 0;
  }

  updatePricePreview() {
    const booking = this.createFromForm();
    this.subscribeToPricePreviewResponse(this.bookingService.pricePreview(booking));
  }

  protected subscribeToPricePreviewResponse(result: Observable<HttpResponse<IBooking>>) {
    result.subscribe(response => this.onPricePreviewSuccess(response), () => this.onPricePreviewError());
  }

  protected onPricePreviewSuccess(result: HttpResponse<IBooking>) {
    this.isSaving = false;
    this.updateForm(result.body);
  }

  protected onPricePreviewError() {
    this.isSaving = false;
    //this.onError("Failed to get price preview!")
  }
}
