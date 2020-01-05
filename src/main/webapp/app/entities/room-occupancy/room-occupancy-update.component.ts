import { Component, OnInit } from '@angular/core';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { HttpResponse, HttpErrorResponse } from '@angular/common/http';
// eslint-disable-next-line @typescript-eslint/no-unused-vars
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import { JhiAlertService } from 'ng-jhipster';
import { IRoomOccupancy, RoomOccupancy } from 'app/shared/model/room-occupancy.model';
import { RoomOccupancyService } from './room-occupancy.service';
import { IBooking } from 'app/shared/model/booking.model';
import { BookingService } from 'app/entities/booking/booking.service';
import { IRoom } from 'app/shared/model/room.model';
import { RoomService } from 'app/entities/room/room.service';

@Component({
  selector: 'jhi-room-occupancy-update',
  templateUrl: './room-occupancy-update.component.html'
})
export class RoomOccupancyUpdateComponent implements OnInit {
  isSaving: boolean;

  bookings: IBooking[];

  rooms: IRoom[];

  editForm = this.fb.group({
    id: [],
    numberAdults: [null, [Validators.required, Validators.min(1), Validators.max(3)]],
    numberChildren: [null, [Validators.required, Validators.min(0), Validators.max(2)]],
    booking: [],
    room: []
  });

  constructor(
    protected jhiAlertService: JhiAlertService,
    protected roomOccupancyService: RoomOccupancyService,
    protected bookingService: BookingService,
    protected roomService: RoomService,
    protected activatedRoute: ActivatedRoute,
    private fb: FormBuilder
  ) {}

  ngOnInit() {
    this.isSaving = false;
    this.activatedRoute.data.subscribe(({ roomOccupancy }) => {
      this.updateForm(roomOccupancy);
    });
    this.bookingService
      .query()
      .pipe(
        filter((mayBeOk: HttpResponse<IBooking[]>) => mayBeOk.ok),
        map((response: HttpResponse<IBooking[]>) => response.body)
      )
      .subscribe((res: IBooking[]) => (this.bookings = res), (res: HttpErrorResponse) => this.onError(res.message));
    this.roomService
      .query()
      .pipe(
        filter((mayBeOk: HttpResponse<IRoom[]>) => mayBeOk.ok),
        map((response: HttpResponse<IRoom[]>) => response.body)
      )
      .subscribe((res: IRoom[]) => (this.rooms = res), (res: HttpErrorResponse) => this.onError(res.message));
  }

  updateForm(roomOccupancy: IRoomOccupancy) {
    this.editForm.patchValue({
      id: roomOccupancy.id,
      numberAdults: roomOccupancy.numberAdults,
      numberChildren: roomOccupancy.numberChildren,
      booking: roomOccupancy.booking,
      room: roomOccupancy.room
    });
  }

  previousState() {
    window.history.back();
  }

  save() {
    this.isSaving = true;
    const roomOccupancy = this.createFromForm();
    if (roomOccupancy.id !== undefined) {
      this.subscribeToSaveResponse(this.roomOccupancyService.update(roomOccupancy));
    } else {
      this.subscribeToSaveResponse(this.roomOccupancyService.create(roomOccupancy));
    }
  }

  private createFromForm(): IRoomOccupancy {
    return {
      ...new RoomOccupancy(),
      id: this.editForm.get(['id']).value,
      numberAdults: this.editForm.get(['numberAdults']).value,
      numberChildren: this.editForm.get(['numberChildren']).value,
      booking: this.editForm.get(['booking']).value,
      room: this.editForm.get(['room']).value
    };
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IRoomOccupancy>>) {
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

  trackBookingById(index: number, item: IBooking) {
    return item.id;
  }

  trackRoomById(index: number, item: IRoom) {
    return item.id;
  }
}
