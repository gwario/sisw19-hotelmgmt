import { Component, OnInit } from '@angular/core';
import { State } from 'app/shared/model/enumerations/state.model';
import { ActivatedRoute } from '@angular/router';

import { IBooking } from 'app/shared/model/booking.model';

enum BookingState {
  ACTIVE = State.ACTIVE,
  CANCELLED = State.CANCELLED
}

@Component({
  selector: 'jhi-booking-detail',
  templateUrl: './booking-detail.component.html',
  styleUrls: ['./booking-detail.component.scss']
})
export class BookingDetailComponent implements OnInit {
  booking: IBooking;

  BookingState = BookingState;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit() {
    this.activatedRoute.data.subscribe(({ booking }) => {
      this.booking = booking;
    });
  }

  previousState() {
    window.history.back();
  }
}
