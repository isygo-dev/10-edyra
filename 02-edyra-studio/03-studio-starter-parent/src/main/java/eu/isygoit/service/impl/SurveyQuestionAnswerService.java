package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.SurveyQuestionAnswer;
import eu.isygoit.repository.AnswerRepository;
import eu.isygoit.service.ISurveyQuestionAnswerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AnswerRepository.class)
public class SurveyQuestionAnswerService
        extends CrudTenantService<Long, SurveyQuestionAnswer, AnswerRepository>
        implements ISurveyQuestionAnswerService {
}