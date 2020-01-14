import { Moment } from 'moment';

export interface IWorkload {
  id?: number;
  startDate?: Moment;
  endDate?: Moment;
  breakIncluded: boolean;
  employeeId?: number;
}

export class Workload implements IWorkload {
  constructor(
    public id?: number,
    public startDate?: Moment,
    public endDate?: Moment,
    public breakIncluded: boolean = true,
    public employeeId?: number
  ) {}
}
