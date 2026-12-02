package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.service.plan.request.ConstraintBuilder;
import eu.isygoit.service.plan.request.ObjectiveBuilder;
import eu.isygoit.service.plan.request.PlanGenerationPolicy;
import eu.isygoit.service.plan.request.PlanRequestAssembler;
import eu.isygoit.service.plan.request.PlanMode;
import eu.isygoit.service.plan.request.SchoolPlanningData;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TeacherPlanningProfileRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.repository.TeachingRequirementRepository;
import eu.isygoit.repository.ResourceRepository;
import eu.isygoit.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TimetablePlanRequestFactory {

    /**
     * Id prefix of the relaxable rule "one teacher per class and requirement".
     */
    static final String SAME_TEACHER_PREFIX = ConstraintBuilder.SAME_TEACHER_PREFIX;
    static final String OBJECTIVE_EARLY_COMPACT_DAYS = ObjectiveBuilder.EARLY_COMPACT_DAYS;
    /**
     * Objective id of the strict level: its request is never retried in a simplified form.
     */
    static final String OBJECTIVE_EARLY_COMPACT_DAYS_STRICT = ObjectiveBuilder.EARLY_COMPACT_DAYS_STRICT;
    static final int DEFAULT_LEVEL = PlanGenerationPolicy.DEFAULT_LEVEL;
    static final int DEFAULT_TIME_LIMIT_SECONDS = PlanGenerationPolicy.DEFAULT_TIME_LIMIT_SECONDS;
    static final int MIN_TIME_LIMIT_SECONDS = PlanGenerationPolicy.MIN_TIME_LIMIT_SECONDS;
    static final int MAX_TIME_LIMIT_SECONDS = PlanGenerationPolicy.MAX_TIME_LIMIT_SECONDS;
    private final PlanRequestAssembler assembler;

    @Autowired
    public TimetablePlanRequestFactory(ITimeTableConfigurationService configurationService,
                                       SchoolYearRepository schoolYearRepository,
                                       SchoolClassRepository schoolClassRepository,
                                       StudentRepository studentRepository,
                                       TeachingRequirementRepository requirementRepository,
                                       TeacherRepository teacherRepository,
                                       TeacherPlanningProfileRepository profileRepository,
                                       RoomRepository roomRepository,
                                       ResourceRepository resourceRepository,
                                       LocaleService localeService,
                                       SchoolPlanningData schoolPlanningData) {
        this.assembler = new PlanRequestAssembler(configurationService, schoolYearRepository, schoolClassRepository,
                requirementRepository, teacherRepository, profileRepository, roomRepository, localeService,
                schoolPlanningData);
    }

    public TimetablePlanRequestFactory(ITimeTableConfigurationService configurationService,
                                       SchoolYearRepository schoolYearRepository,
                                       SchoolClassRepository schoolClassRepository,
                                       StudentRepository studentRepository,
                                       TeachingRequirementRepository requirementRepository,
                                       TeacherRepository teacherRepository,
                                       TeacherPlanningProfileRepository profileRepository,
                                       RoomRepository roomRepository,
                                       ResourceRepository resourceRepository,
                                       LocaleService localeService) {
        this(configurationService, schoolYearRepository, schoolClassRepository, studentRepository,
                requirementRepository, teacherRepository, profileRepository, roomRepository, resourceRepository,
                localeService, new SchoolPlanningData(studentRepository, resourceRepository));
    }

    /**
     * 1 flexible: hard rules only, fast. 2 balanced (default): preferences, comfort objective, relaxable one-teacher
     * rule. 3 demanding: same as 2 with a longer search that proves optimality. 4 strict: the one-teacher rule is
     * mandatory, long search, no simplified retry (a failure is explained instead).
     */
    static Profile profile(int level) {
        PlanGenerationPolicy.Profile profile = PlanGenerationPolicy.profile(level);
        return new Profile(profile.comfort(), profile.sameTeacher(), profile.strict(), profile.seconds(), profile.gap());
    }

    /**
     * A request that a simplified one may replace when it finds no timetable in time: it carries the comfort objective
     * of the levels 2 and 3 (not the strict one of the level 4).
     */
    static boolean retryable(PlanningRequest request) {
        return request != null && request.objectives().stream()
                .anyMatch(objective -> ObjectiveBuilder.isComfortObjective(objective.id()));
    }

    /**
     * The time limit asked for, kept between {@link #MIN_TIME_LIMIT_SECONDS} and {@link #MAX_TIME_LIMIT_SECONDS}.
     */
    static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input) {
        return PlanGenerationPolicy.timeLimitSeconds(input);
    }

    static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input, int levelDefault) {
        return PlanGenerationPolicy.timeLimitSeconds(input, levelDefault);
    }

    public PlanningRequest create(String tenant, TimeTablePlanGenerationRequestDto input) {
        return create(tenant, input, PlanMode.FULL);
    }

    /**
     * Builds the requested planning mode. {@link PlanMode#ESSENTIAL} keeps only hard rules and may search twice as long.
     */
    public PlanningRequest create(String tenant, TimeTablePlanGenerationRequestDto input, PlanMode mode) {
        return createWithProfile(tenant, input, mode).request();
    }

    public BuiltPlanningRequest createWithProfile(
            String tenant, TimeTablePlanGenerationRequestDto input, PlanMode mode) {
        PlanRequestAssembler.AssembledRequest assembled = assembler.create(tenant, input, mode);
        return new BuiltPlanningRequest(assembled.request(), assembled.profile(), assembled.notes());
    }

    static String profileName(int generationLevel) {
        return PlanGenerationPolicy.profileName(generationLevel);
    }

    List<PrecedenceRef> consecutiveSessionPredecessors(TeachingRequirement requirement, int session,
                                                       String classCode) {
        return ConstraintBuilder.consecutiveSessionPredecessors(requirement, session, classCode);
    }

    /**
     * What a demand level of the configuration means for the request (see {@link #profile(int)}).
     *
     * @param comfort     the comfort objective and the soft preferences are sent
     * @param sameTeacher one teacher for all the sessions of a class and requirement
     * @param strict      that rule is mandatory instead of relaxable, and the request is never simplified afterwards
     * @param seconds     default time limit
     * @param gap         relative gap at which the search stops
     */
    record Profile(boolean comfort, boolean sameTeacher, boolean strict, int seconds, double gap) {
    }

    public record BuiltPlanningRequest(PlanningRequest request, String profile,
                                       java.util.List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> notes) {
        public BuiltPlanningRequest {
            notes = notes == null ? java.util.List.of() : java.util.List.copyOf(notes);
        }

        public BuiltPlanningRequest(PlanningRequest request, String profile) {
            this(request, profile, java.util.List.of());
        }
    }

}
