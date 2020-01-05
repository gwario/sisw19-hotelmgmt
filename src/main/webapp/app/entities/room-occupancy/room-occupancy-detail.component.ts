import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { IRoomOccupancy } from 'app/shared/model/room-occupancy.model';

@Component({
  selector: 'jhi-room-occupancy-detail',
  templateUrl: './room-occupancy-detail.component.html'
})
export class RoomOccupancyDetailComponent implements OnInit {
  roomOccupancy: IRoomOccupancy;

  constructor(protected activatedRoute: ActivatedRoute) {}

  ngOnInit() {
    this.activatedRoute.data.subscribe(({ roomOccupancy }) => {
      this.roomOccupancy = roomOccupancy;
    });
  }

  previousState() {
    window.history.back();
  }
}
