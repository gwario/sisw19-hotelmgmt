import { Injectable } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { Resolve, ActivatedRouteSnapshot, RouterStateSnapshot, Routes } from '@angular/router';
import { JhiResolvePagingParams } from 'ng-jhipster';
import { UserRouteAccessService } from 'app/core/auth/user-route-access-service';
import { Observable, of } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import { RoomOccupancy } from 'app/shared/model/room-occupancy.model';
import { RoomOccupancyService } from './room-occupancy.service';
import { RoomOccupancyComponent } from './room-occupancy.component';
import { RoomOccupancyDetailComponent } from './room-occupancy-detail.component';
import { RoomOccupancyUpdateComponent } from './room-occupancy-update.component';
import { RoomOccupancyDeletePopupComponent } from './room-occupancy-delete-dialog.component';
import { IRoomOccupancy } from 'app/shared/model/room-occupancy.model';

@Injectable({ providedIn: 'root' })
export class RoomOccupancyResolve implements Resolve<IRoomOccupancy> {
  constructor(private service: RoomOccupancyService) {}

  resolve(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Observable<IRoomOccupancy> {
    const id = route.params['id'];
    if (id) {
      return this.service.find(id).pipe(
        filter((response: HttpResponse<RoomOccupancy>) => response.ok),
        map((roomOccupancy: HttpResponse<RoomOccupancy>) => roomOccupancy.body)
      );
    }
    return of(new RoomOccupancy());
  }
}

export const roomOccupancyRoute: Routes = [
  {
    path: '',
    component: RoomOccupancyComponent,
    resolve: {
      pagingParams: JhiResolvePagingParams
    },
    data: {
      authorities: ['ROLE_USER'],
      defaultSort: 'id,asc',
      pageTitle: 'hotelManagementApp.roomOccupancy.home.title'
    },
    canActivate: [UserRouteAccessService]
  },
  {
    path: ':id/view',
    component: RoomOccupancyDetailComponent,
    resolve: {
      roomOccupancy: RoomOccupancyResolve
    },
    data: {
      authorities: ['ROLE_USER'],
      pageTitle: 'hotelManagementApp.roomOccupancy.home.title'
    },
    canActivate: [UserRouteAccessService]
  },
  {
    path: 'new',
    component: RoomOccupancyUpdateComponent,
    resolve: {
      roomOccupancy: RoomOccupancyResolve
    },
    data: {
      authorities: ['ROLE_USER'],
      pageTitle: 'hotelManagementApp.roomOccupancy.home.title'
    },
    canActivate: [UserRouteAccessService]
  },
  {
    path: ':id/edit',
    component: RoomOccupancyUpdateComponent,
    resolve: {
      roomOccupancy: RoomOccupancyResolve
    },
    data: {
      authorities: ['ROLE_USER'],
      pageTitle: 'hotelManagementApp.roomOccupancy.home.title'
    },
    canActivate: [UserRouteAccessService]
  }
];

export const roomOccupancyPopupRoute: Routes = [
  {
    path: ':id/delete',
    component: RoomOccupancyDeletePopupComponent,
    resolve: {
      roomOccupancy: RoomOccupancyResolve
    },
    data: {
      authorities: ['ROLE_USER'],
      pageTitle: 'hotelManagementApp.roomOccupancy.home.title'
    },
    canActivate: [UserRouteAccessService],
    outlet: 'popup'
  }
];
