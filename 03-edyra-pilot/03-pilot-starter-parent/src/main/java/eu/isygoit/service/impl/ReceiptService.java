package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Receipt;
import eu.isygoit.repository.ReceiptRepository;
import eu.isygoit.service.IReceiptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = ReceiptRepository.class)
public class ReceiptService
        extends CrudTenantService<Long, Receipt, ReceiptRepository>
        implements IReceiptService {
}