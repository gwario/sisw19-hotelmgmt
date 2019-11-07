import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { of } from 'rxjs';

import { HotelManagementTestModule } from '../../../test.module';
import { VacationUpdateComponent } from 'app/entities/vacation/vacation-update.component';
import { VacationService } from 'app/entities/vacation/vacation.service';
import { Vacation } from 'app/shared/model/vacation.model';

describe('Component Tests', () => {
  describe('Vacation Management Update Component', () => {
    let comp: VacationUpdateComponent;
    let fixture: ComponentFixture<VacationUpdateComponent>;
    let service: VacationService;

    beforeEach(() => {
      TestBed.configureTestingModule({
        imports: [HotelManagementTestModule],
        declarations: [VacationUpdateComponent],
        providers: [FormBuilder]
      })
        .overrideTemplate(VacationUpdateComponent, '')
        .compileComponents();

      fixture = TestBed.createComponent(VacationUpdateComponent);
      comp = fixture.componentInstance;
      service = fixture.debugElement.injector.get(VacationService);
    });

    describe('save', () => {
      it('Should call update service on save for existing entity', fakeAsync(() => {
        // GIVEN
        const entity = new Vacation(123);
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
        const entity = new Vacation();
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
