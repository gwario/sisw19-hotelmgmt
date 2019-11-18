import { ComponentFixture, TestBed, inject, fakeAsync, tick } from '@angular/core/testing';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { of } from 'rxjs';
import { JhiEventManager } from 'ng-jhipster';

import { HotelManagementTestModule } from '../../../test.module';
import { BookingDeleteDialogComponent } from 'app/entities/booking/booking-delete-dialog.component';
import { BookingService } from 'app/entities/booking/booking.service';

describe('Component Tests', () => {
  describe('Booking Management Delete Component', () => {
    let comp: BookingDeleteDialogComponent;
    let fixture: ComponentFixture<BookingDeleteDialogComponent>;
    let service: BookingService;
    let mockEventManager: any;
    let mockActiveModal: any;

    beforeEach(() => {
      TestBed.configureTestingModule({
        imports: [HotelManagementTestModule],
        declarations: [BookingDeleteDialogComponent]
      })
        .overrideTemplate(BookingDeleteDialogComponent, '')
        .compileComponents();
      fixture = TestBed.createComponent(BookingDeleteDialogComponent);
      comp = fixture.componentInstance;
      service = fixture.debugElement.injector.get(BookingService);
      mockEventManager = fixture.debugElement.injector.get(JhiEventManager);
      mockActiveModal = fixture.debugElement.injector.get(NgbActiveModal);
    });

    describe('confirmDelete', () => {
      it('Should call delete service on confirmDelete', inject(
        [],
        fakeAsync(() => {
          // GIVEN
          spyOn(service, 'cancel').and.returnValue(of({}));

          // WHEN
          comp.confirmDelete(123);
          tick();

          // THEN
          expect(service.cancel).toHaveBeenCalledWith(123);
          expect(mockActiveModal.dismissSpy).toHaveBeenCalled();
          expect(mockEventManager.broadcastSpy).toHaveBeenCalled();
        })
      ));
    });
  });
});
