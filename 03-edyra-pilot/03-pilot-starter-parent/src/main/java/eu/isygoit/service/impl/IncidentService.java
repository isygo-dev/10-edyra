package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IncidentOwnerType;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Incident;
import eu.isygoit.model.Staff;
import eu.isygoit.model.Student;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.IncidentRepository;
import eu.isygoit.repository.StaffRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.service.IIncidentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = IncidentRepository.class)
public class IncidentService
        extends CodeAssignableTenantService<Long, Incident, IncidentRepository>
        implements IIncidentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Override
    public Incident beforeCreate(String tenant, Incident incident) {
        requireIssuer(incident);
        return super.beforeCreate(tenant, incident);
    }

    @Override
    @Transactional
    public Incident update(String tenant, Incident incident) {
        requireIssuer(incident);
        return super.update(tenant, incident);
    }

    @Transactional
    public Incident createRelated(String tenant,
                                  IncidentOwnerType ownerType,
                                  Long ownerId,
                                  Incident incident) {
        if (ownerType == null || ownerId == null) {
            throw new BadRequestException("An incident owner is required");
        }

        return switch (ownerType) {
            case STUDENT -> createForStudent(tenant, ownerId, incident);
            case TEACHER -> createForTeacher(tenant, ownerId, incident);
            case STAFF -> createForStaff(tenant, ownerId, incident);
        };
    }

    private Incident createForStudent(String tenant, Long studentId, Incident incident) {
        Student student = studentRepository.findById(studentId)
                .filter(item -> belongsToTenant(item.getTenant(), tenant))
                .orElseThrow(() -> new BadRequestException("Student does not exist for this tenant"));
        Incident created = super.create(tenant, incident);
        student.getIncidents().add(created);
        studentRepository.save(student);
        return created;
    }

    private Incident createForTeacher(String tenant, Long teacherId, Incident incident) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .filter(item -> belongsToTenant(item.getTenant(), tenant))
                .orElseThrow(() -> new BadRequestException("Teacher does not exist for this tenant"));
        Incident created = super.create(tenant, incident);
        teacher.getIncidents().add(created);
        teacherRepository.save(teacher);
        return created;
    }

    private Incident createForStaff(String tenant, Long staffId, Incident incident) {
        Staff staff = staffRepository.findById(staffId)
                .filter(item -> belongsToTenant(item.getTenant(), tenant))
                .orElseThrow(() -> new BadRequestException("Staff member does not exist for this tenant"));
        Incident created = super.create(tenant, incident);
        staff.getIncidents().add(created);
        staffRepository.save(staff);
        return created;
    }

    private static boolean belongsToTenant(String ownerTenant, String tenant) {
        return StringUtils.hasText(tenant) && tenant.equalsIgnoreCase(ownerTenant);
    }

    private static void requireIssuer(Incident incident) {
        if (incident == null || !StringUtils.hasText(incident.getIssuer())) {
            throw new BadRequestException("Incident issuer is required");
        }
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Incident.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("INC")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}