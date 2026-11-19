package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectDmsLinkedFileService;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.model.InstitutionProfile;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.repository.InstitutionProfileRepository;
import eu.isygoit.service.IInstitutionProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = InstitutionProfileRepository.class)
public class InstitutionProfileService
        extends CrudService<Long, InstitutionProfile, InstitutionProfileRepository>
        implements IInstitutionProfileService {
}