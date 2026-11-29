package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.MessageMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageLinkedFileDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.MessageLinkedFileMapper;
import eu.isygoit.mapper.MessageMapper;
import eu.isygoit.mapper.MessageMinMapper;
import eu.isygoit.model.Message;
import eu.isygoit.service.impl.MessageMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link Message}.
 * <p>
 * Mirrors {@link InstitutionMultiFileController} for consistency across the studio domain.
 */

@InjectMapper(mapper = MessageMapper.class, minMapper = MessageMinMapper.class)
@InjectService(MessageMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/message")
public class MessageMultiFileController
        extends MappedMultiFileTenatController<Long, Message, MessageLinkedFileDto,
        MessageMinDto, MessageDto, MessageMultiFileService>
        implements MessageMultiFileServiceApi {

    @Autowired
    private MessageLinkedFileMapper studentLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return studentLinkedFileMapper;
    }
}