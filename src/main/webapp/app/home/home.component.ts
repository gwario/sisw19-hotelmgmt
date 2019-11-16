import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { JhiEventManager } from 'ng-jhipster';

import { LoginModalService } from 'app/core/login/login-modal.service';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/user/account.model';
import * as jQuery from 'jquery';
import 'jquery-easing';

@Component({
  selector: 'jhi-home',
  templateUrl: './home.component.html',
  styleUrls: ['home.scss']
})
export class HomeComponent implements OnInit, OnDestroy {
  account: Account;
  authSubscription: Subscription;
  modalRef: NgbModalRef;

  constructor(
    private accountService: AccountService,
    private loginModalService: LoginModalService,
    private eventManager: JhiEventManager
  ) {}

  ngOnInit() {
    this.accountService.identity().subscribe((account: Account) => {
      this.account = account;
    });
    this.registerAuthenticationSuccess();

    // Smooth scrolling using jQuery easing
    jQuery('a.js-scroll-trigger[href*="#"]:not([href="#"])').on('click', e => {
      if (
        location.pathname.replace(/^\//, '') === e.currentTarget.pathname.replace(/^\//, '') &&
        location.hostname === e.currentTarget.hostname
      ) {
        let target = jQuery(e.currentTarget.hash);
        target = target.length ? target : jQuery('[name=' + e.currentTarget.hash.slice(1) + ']');
        if (target.length) {
          jQuery('html, body').animate(
            {
              scrollTop: target.offset().top
            },
            1000,
            'easeInOutExpo'
          );
          return false;
        }
      }
    });

    // Scroll to top button appear
    jQuery(document).on('scroll', e => {
      const scrollDistance = jQuery(e.currentTarget).scrollTop();
      if (scrollDistance > 100) {
        jQuery('.scroll-to-top').fadeIn();
      } else {
        jQuery('.scroll-to-top').fadeOut();
      }
    });
  }

  registerAuthenticationSuccess() {
    this.authSubscription = this.eventManager.subscribe('authenticationSuccess', message => {
      this.accountService.identity().subscribe(account => {
        this.account = account;
      });
    });
  }

  isAuthenticated() {
    return this.accountService.isAuthenticated();
  }

  login() {
    this.modalRef = this.loginModalService.open();
  }

  ngOnDestroy() {
    if (this.authSubscription) {
      this.eventManager.destroy(this.authSubscription);
    }
  }
}
