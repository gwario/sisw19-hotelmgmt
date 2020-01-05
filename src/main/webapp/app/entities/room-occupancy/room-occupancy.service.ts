import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { SERVER_API_URL } from 'app/app.constants';
import { createRequestOption } from 'app/shared/util/request-util';
import { IRoomOccupancy } from 'app/shared/model/room-occupancy.model';

type EntityResponseType = HttpResponse<IRoomOccupancy>;
type EntityArrayResponseType = HttpResponse<IRoomOccupancy[]>;

@Injectable({ providedIn: 'root' })
export class RoomOccupancyService {
  public resourceUrl = SERVER_API_URL + 'api/room-occupancies';

  constructor(protected http: HttpClient) {}

  create(roomOccupancy: IRoomOccupancy): Observable<EntityResponseType> {
    return this.http.post<IRoomOccupancy>(this.resourceUrl, roomOccupancy, { observe: 'response' });
  }

  update(roomOccupancy: IRoomOccupancy): Observable<EntityResponseType> {
    return this.http.put<IRoomOccupancy>(this.resourceUrl, roomOccupancy, { observe: 'response' });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IRoomOccupancy>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IRoomOccupancy[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<any>> {
    return this.http.delete<any>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }
}
