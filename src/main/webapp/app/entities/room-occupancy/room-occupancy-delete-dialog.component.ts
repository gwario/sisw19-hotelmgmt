import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { NgbActiveModal, NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { JhiEventManager } from 'ng-jhipster';

import { IRoomOccupancy } from 'app/shared/model/room-occupancy.model';
import { RoomOccupancyService } from './room-occupancy.service';

@Component({
  selector: 'jhi-room-occupancy-delete-dialog',
  templateUrl: './room-occupancy-delete-dialog.component.html'
})
export class RoomOccupancyDeleteDialogComponent {
  roomOccupancy: IRoomOccupancy;

  constructor(
    protected roomOccupancyService: RoomOccupancyService,
    public activeModal: NgbActiveModal,
    protected eventManager: JhiEventManager
  ) {}

  clear() {
    this.activeModal.dismiss('cancel');
  }

  confirmDelete(id: number) {
    this.roomOccupancyService.delete(id).subscribe(response => {
      this.eventManager.broadcast({
        name: 'roomOccupancyListModification',
        content: 'Deleted an roomOccupancy'
      });
      this.activeModal.dismiss(true);
    });
  }
}

@Component({
  selector: 'jhi-room-occupancy-delete-popup',
  template: ''
})
export class RoomOccupancyDeletePopupComponent implements OnInit, OnDestroy {
  protected ngbModalRef: NgbModalRef;

  constructor(protected activatedRoute: ActivatedRoute, protected router: Router, protected modalService: NgbModal) {}

  ngOnInit() {
    this.activatedRoute.data.subscribe(({ roomOccupancy }) => {
      setTimeout(() => {
        this.ngbModalRef = this.modalService.open(RoomOccupancyDeleteDialogComponent as Component, { size: 'lg', backdrop: 'static' });
        this.ngbModalRef.componentInstance.roomOccupancy = roomOccupancy;
        this.ngbModalRef.result.then(
          result => {
            this.router.navigate(['/room-occupancy', { outlets: { popup: null } }]);
            this.ngbModalRef = null;
          },
          reason => {
            this.router.navigate(['/room-occupancy', { outlets: { popup: null } }]);
            this.ngbModalRef = null;
          }
        );
      }, 0);
    });
  }

  ngOnDestroy() {
    this.ngbModalRef = null;
  }
}
