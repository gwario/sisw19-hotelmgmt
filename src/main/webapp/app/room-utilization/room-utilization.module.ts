import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { HotelManagementSharedModule } from 'app/shared/shared.module';
import { RoomUtilizationComponent } from 'app/room-utilization/room-utilization.component';
import { ROOM_UTILIZATION_ROUTE } from 'app/room-utilization/room-utilization.route';

@NgModule({
  imports: [HotelManagementSharedModule, RouterModule.forChild([ROOM_UTILIZATION_ROUTE])],
  declarations: [RoomUtilizationComponent]
})
export class HotelManagementRoomUtilizationModule {}
