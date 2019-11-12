import { Route } from '@angular/router';

import { RoomUtilizationComponent } from 'app/room-utilization/room-utilization.component';

export const ROOM_UTILIZATION_ROUTE: Route = {
  path: 'room-utilization',
  component: RoomUtilizationComponent,
  data: {
    authorities: ['ROLE_USER'],
    pageTitle: 'hotelManagementApp.roomUtilization.title'
  }
};
