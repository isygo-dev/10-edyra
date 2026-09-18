package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Report;

public interface IReportService extends ICrudTenantServiceOperations<Long, Report> {
}