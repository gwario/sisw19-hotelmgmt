import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';

import { HotelManagementTestModule } from '../../../test.module';
import { RoomOccupancyDetailComponent } from 'app/entities/room-occupancy/room-occupancy-detail.component';
import { RoomOccupancy } from 'app/shared/model/room-occupancy.model';

describe('Component Tests', () => {
  describe('RoomOccupancy Management Detail Component', () => {
    let comp: RoomOccupancyDetailComponent;
    let fixture: ComponentFixture<RoomOccupancyDetailComponent>;
    const route = ({ data: of({ roomOccupancy: new RoomOccupancy(123) }) } as any) as ActivatedRoute;

    beforeEach(() => {
      TestBed.configureTestingModule({
        imports: [HotelManagementTestModule],
        declarations: [RoomOccupancyDetailComponent],
        providers: [{ provide: ActivatedRoute, useValue: route }]
      })
        .overrideTemplate(RoomOccupancyDetailComponent, '')
        .compileComponents();
      fixture = TestBed.createComponent(RoomOccupancyDetailComponent);
      comp = fixture.componentInstance;
    });

    describe('OnInit', () => {
      it('Should call load all on init', () => {
        // GIVEN

        // WHEN
        comp.ngOnInit();

        // THEN
        expect(comp.roomOccupancy).toEqual(jasmine.objectContaining({ id: 123 }));
      });
    });
  });
});
