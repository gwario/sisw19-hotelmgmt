import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { of } from 'rxjs';

import { HotelManagementTestModule } from '../../../test.module';
import { RoomOccupancyUpdateComponent } from 'app/entities/room-occupancy/room-occupancy-update.component';
import { RoomOccupancyService } from 'app/entities/room-occupancy/room-occupancy.service';
import { RoomOccupancy } from 'app/shared/model/room-occupancy.model';

describe('Component Tests', () => {
  describe('RoomOccupancy Management Update Component', () => {
    let comp: RoomOccupancyUpdateComponent;
    let fixture: ComponentFixture<RoomOccupancyUpdateComponent>;
    let service: RoomOccupancyService;

    beforeEach(() => {
      TestBed.configureTestingModule({
        imports: [HotelManagementTestModule],
        declarations: [RoomOccupancyUpdateComponent],
        providers: [FormBuilder]
      })
        .overrideTemplate(RoomOccupancyUpdateComponent, '')
        .compileComponents();

      fixture = TestBed.createComponent(RoomOccupancyUpdateComponent);
      comp = fixture.componentInstance;
      service = fixture.debugElement.injector.get(RoomOccupancyService);
    });

    describe('save', () => {
      it('Should call update service on save for existing entity', fakeAsync(() => {
        // GIVEN
        const entity = new RoomOccupancy(123);
        spyOn(service, 'update').and.returnValue(of(new HttpResponse({ body: entity })));
        comp.updateForm(entity);
        // WHEN
        comp.save();
        tick(); // simulate async

        // THEN
        expect(service.update).toHaveBeenCalledWith(entity);
        expect(comp.isSaving).toEqual(false);
      }));

      it('Should call create service on save for new entity', fakeAsync(() => {
        // GIVEN
        const entity = new RoomOccupancy();
        spyOn(service, 'create').and.returnValue(of(new HttpResponse({ body: entity })));
        comp.updateForm(entity);
        // WHEN
        comp.save();
        tick(); // simulate async

        // THEN
        expect(service.create).toHaveBeenCalledWith(entity);
        expect(comp.isSaving).toEqual(false);
      }));
    });
  });
});
