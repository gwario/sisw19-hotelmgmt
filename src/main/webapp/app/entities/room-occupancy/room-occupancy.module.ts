import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { HotelManagementSharedModule } from 'app/shared/shared.module';
import { RoomOccupancyComponent } from './room-occupancy.component';
import { RoomOccupancyDetailComponent } from './room-occupancy-detail.component';
import { RoomOccupancyUpdateComponent } from './room-occupancy-update.component';
import { RoomOccupancyDeletePopupComponent, RoomOccupancyDeleteDialogComponent } from './room-occupancy-delete-dialog.component';
import { roomOccupancyRoute, roomOccupancyPopupRoute } from './room-occupancy.route';

const ENTITY_STATES = [...roomOccupancyRoute, ...roomOccupancyPopupRoute];

@NgModule({
  imports: [HotelManagementSharedModule, RouterModule.forChild(ENTITY_STATES)],
  declarations: [
    RoomOccupancyComponent,
    RoomOccupancyDetailComponent,
    RoomOccupancyUpdateComponent,
    RoomOccupancyDeleteDialogComponent,
    RoomOccupancyDeletePopupComponent
  ],
  entryComponents: [RoomOccupancyDeleteDialogComponent]
})
export class HotelManagementRoomOccupancyModule {}
