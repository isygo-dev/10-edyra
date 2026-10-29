package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.model.SurveyQuestion;
import eu.isygoit.repository.QuestionRepository;
import eu.isygoit.service.ISurveyQuestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = QuestionRepository.class)
public class SurveyQuestionService
        extends CrudService<Long, SurveyQuestion, QuestionRepository>
        implements ISurveyQuestionService {
}