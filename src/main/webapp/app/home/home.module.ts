import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

import { HotelmanagerSharedModule } from 'app/shared/shared.module';
import { HOME_ROUTE } from './home.route';
import { HomeComponent } from './home.component';

@NgModule({
  imports: [HotelmanagerSharedModule, RouterModule.forChild([HOME_ROUTE])],
  declarations: [HomeComponent]
})
export class HotelmanagerHomeModule {}
