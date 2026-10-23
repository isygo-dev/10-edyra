package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Question;
import eu.isygoit.repository.QuestionRepository;
import eu.isygoit.service.IQuestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = QuestionRepository.class)
public class QuestionService
        extends CrudService<Long, Question, QuestionRepository>
        implements IQuestionService {
}