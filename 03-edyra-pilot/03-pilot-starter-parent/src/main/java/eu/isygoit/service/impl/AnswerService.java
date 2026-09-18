package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Answer;
import eu.isygoit.repository.AnswerRepository;
import eu.isygoit.service.IAnswerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AnswerRepository.class)
public class AnswerService
        extends CrudTenantService<Long, Answer, AnswerRepository>
        implements IAnswerService {
}