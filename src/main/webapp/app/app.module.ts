import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import './vendor';
import { HotelmanagerSharedModule } from 'app/shared/shared.module';
import { HotelmanagerCoreModule } from 'app/core/core.module';
import { HotelmanagerAppRoutingModule } from './app-routing.module';
import { HotelmanagerHomeModule } from './home/home.module';
import { HotelmanagerEntityModule } from './entities/entity.module';
// jhipster-needle-angular-add-module-import JHipster will add new module here
import { JhiMainComponent } from './layouts/main/main.component';
import { NavbarComponent } from './layouts/navbar/navbar.component';
import { FooterComponent } from './layouts/footer/footer.component';
import { PageRibbonComponent } from './layouts/profiles/page-ribbon.component';
import { ErrorComponent } from './layouts/error/error.component';

@NgModule({
  imports: [
    BrowserModule,
    HotelmanagerSharedModule,
    HotelmanagerCoreModule,
    HotelmanagerHomeModule,
    // jhipster-needle-angular-add-module JHipster will add new module here
    HotelmanagerEntityModule,
    HotelmanagerAppRoutingModule
  ],
  declarations: [JhiMainComponent, NavbarComponent, ErrorComponent, PageRibbonComponent, FooterComponent],
  bootstrap: [JhiMainComponent]
})
export class HotelmanagerAppModule {}
