package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CalendarService {

    private final List<CalendarEventDto> events = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final Random random = new Random();

    private record EventTemplate(
            String title,
            String description,
            List<String> locations,
            List<String> participantPool,
            List<String> documentPool,
            boolean weekendFriendly,
            int startHour,
            int endHourExclusive,
            int minDurationMinutes,
            int maxDurationMinutes
    ) {
    }

    // ─── Realistic participant pools ────────────────────────────────

    private static final List<String> TEACHERS = List.of(
            "Mme Dupont (Professeure de Mathématiques)", "M. Lefèvre (Professeur de Français)",
            "Mme Girard (Professeure d'Histoire-Géographie)", "M. Bernard (Professeur de SVT)",
            "Mme Rousseau (Professeure d'Anglais)", "M. Moreau (Professeur d'EPS)",
            "Mme Fontaine (Professeure de Physique-Chimie)", "M. Lambert (Professeur de Technologie)"
    );

    private static final List<String> ADMIN_STAFF = List.of(
            "Mme Petit (Proviseure)", "M. Simon (Proviseur adjoint)",
            "Mme Michel (CPE)", "M. Garcia (Gestionnaire)",
            "Mme Laurent (Secrétaire de direction)", "M. Roux (Intendant)"
    );

    private static final List<String> PARENTS_STUDENTS = List.of(
            "Délégués de classe 3ème A", "Délégués de classe 4ème B",
            "Association des parents d'élèves", "Délégués de classe 2nde C",
            "Conseil de vie collégienne", "Délégués de classe 1ère D"
    );

    private static final List<String> EXTERNAL_GUESTS = List.of(
            "Infirmière scolaire", "Psychologue scolaire", "Intervenant Forum des métiers",
            "Représentant du rectorat", "Compagnie théâtrale partenaire", "Entraîneur sportif externe"
    );

    // ─── Event templates: title/description/location/participants are coherent ────

    private static final List<EventTemplate> TEMPLATES = List.of(
            new EventTemplate("Conseil de classe",
                    "Bilan trimestriel des résultats et du comportement des élèves de la classe.",
                    List.of("Salle de réunion A", "Salle des professeurs"),
                    join(TEACHERS, ADMIN_STAFF, PARENTS_STUDENTS),
                    List.of("compte_rendu_conseil_classe.pdf", "releve_notes_trimestre.pdf"),
                    false, 17, 20, 60, 120),

            new EventTemplate("Réunion pédagogique",
                    "Coordination des équipes enseignantes sur la progression des programmes.",
                    List.of("Salle des professeurs", "Salle de réunion A"),
                    join(TEACHERS, ADMIN_STAFF),
                    List.of("ordre_du_jour_pedagogique.pdf"),
                    false, 16, 18, 45, 90),

            new EventTemplate("Examen de Mathématiques",
                    "Épreuve écrite portant sur le programme du trimestre en cours.",
                    List.of("Salle 101", "Salle 102", "Amphithéâtre"),
                    join(TEACHERS),
                    List.of("sujet_examen_mathematiques.pdf", "grille_correction_maths.pdf"),
                    false, 8, 12, 60, 120),

            new EventTemplate("Examen de Français",
                    "Épreuve écrite de compréhension et d'expression écrite.",
                    List.of("Salle 101", "Salle 102", "Amphithéâtre"),
                    join(TEACHERS),
                    List.of("sujet_examen_francais.pdf", "grille_correction_francais.pdf"),
                    false, 8, 12, 60, 180),

            new EventTemplate("Atelier d'orientation",
                    "Information sur les filières et parcours de l'enseignement supérieur.",
                    List.of("Amphithéâtre", "Salle de conférence"),
                    join(ADMIN_STAFF, EXTERNAL_GUESTS, PARENTS_STUDENTS),
                    List.of("brochure_orientation.pdf"),
                    false, 13, 17, 60, 90),

            new EventTemplate("Sortie scolaire",
                    "Visite pédagogique en lien avec le programme d'enseignement.",
                    List.of("Musée", "Bibliothèque"),
                    join(TEACHERS, PARENTS_STUDENTS),
                    List.of("autorisation_sortie.pdf", "feuille_route_sortie.pdf"),
                    false, 9, 16, 180, 300),

            new EventTemplate("Réunion parents-professeurs",
                    "Échange individuel entre les familles et l'équipe enseignante.",
                    List.of("Salle des professeurs", "Salle de réunion A"),
                    join(TEACHERS, PARENTS_STUDENTS),
                    List.of(),
                    false, 17, 20, 90, 180),

            new EventTemplate("Cours de soutien",
                    "Séance de remédiation pour les élèves en difficulté.",
                    List.of("Salle 102", "Bibliothèque"),
                    join(TEACHERS),
                    List.of("exercices_soutien.pdf"),
                    false, 16, 18, 45, 60),

            new EventTemplate("Conférence",
                    "Intervention thématique ouverte aux élèves et aux familles.",
                    List.of("Amphithéâtre"),
                    join(EXTERNAL_GUESTS, ADMIN_STAFF),
                    List.of("support_conference.pdf"),
                    false, 14, 17, 60, 90),

            new EventTemplate("Tournoi sportif",
                    "Compétition sportive inter-établissements.",
                    List.of("Terrain de sport"),
                    join(EXTERNAL_GUESTS, PARENTS_STUDENTS),
                    List.of("reglement_tournoi.pdf"),
                    true, 9, 17, 120, 240),

            new EventTemplate("Spectacle de fin d'année",
                    "Représentation artistique préparée par les élèves.",
                    List.of("Amphithéâtre", "Salle de musique"),
                    join(TEACHERS, PARENTS_STUDENTS, EXTERNAL_GUESTS),
                    List.of("programme_spectacle.pdf"),
                    true, 18, 21, 90, 150),

            new EventTemplate("Réunion de direction",
                    "Point hebdomadaire de l'équipe de direction sur la vie de l'établissement.",
                    List.of("Salle de réunion A"),
                    join(ADMIN_STAFF),
                    List.of("ordre_du_jour_direction.pdf"),
                    false, 8, 9, 45, 60),

            new EventTemplate("Commission de suivi",
                    "Suivi personnalisé des élèves signalés en difficulté scolaire ou sociale.",
                    List.of("Salle de réunion A"),
                    join(ADMIN_STAFF, TEACHERS, EXTERNAL_GUESTS),
                    List.of("dossier_suivi_eleve.pdf"),
                    false, 13, 15, 45, 60),

            new EventTemplate("Journée portes ouvertes",
                    "Présentation de l'établissement aux futurs élèves et à leurs familles.",
                    List.of("Cour de récréation", "Amphithéâtre"),
                    join(ADMIN_STAFF, TEACHERS, PARENTS_STUDENTS),
                    List.of("plaquette_etablissement.pdf"),
                    true, 9, 17, 180, 360),

            new EventTemplate("Atelier théâtre",
                    "Séance d'expression théâtrale animée par une compagnie partenaire.",
                    List.of("Salle d'arts plastiques", "Amphithéâtre"),
                    join(EXTERNAL_GUESTS, PARENTS_STUDENTS),
                    List.of(),
                    false, 16, 18, 60, 90),

            new EventTemplate("Concert",
                    "Concert de la chorale et de l'orchestre de l'école.",
                    List.of("Salle de musique", "Amphithéâtre"),
                    join(TEACHERS, PARENTS_STUDENTS),
                    List.of("programme_concert.pdf"),
                    true, 18, 20, 60, 90),

            new EventTemplate("Exposition de travaux",
                    "Exposition des réalisations des élèves en arts plastiques.",
                    List.of("Salle d'arts plastiques", "Cour de récréation"),
                    join(TEACHERS, PARENTS_STUDENTS),
                    List.of(),
                    true, 10, 17, 120, 240),

            new EventTemplate("Forum des métiers",
                    "Rencontre avec des professionnels pour présenter différents métiers.",
                    List.of("Amphithéâtre", "Cour de récréation"),
                    join(EXTERNAL_GUESTS, PARENTS_STUDENTS, ADMIN_STAFF),
                    List.of("liste_intervenants_forum.pdf"),
                    false, 9, 17, 180, 300),

            new EventTemplate("Compétition inter-classes",
                    "Challenge sportif ou académique entre les classes de l'établissement.",
                    List.of("Terrain de sport", "Amphithéâtre"),
                    join(TEACHERS, PARENTS_STUDENTS),
                    List.of("classement_competition.pdf"),
                    false, 14, 17, 90, 150),

            new EventTemplate("Fête de l'école",
                    "Événement festif de fin d'année réunissant élèves, familles et personnel.",
                    List.of("Cour de récréation", "Terrain de sport"),
                    join(TEACHERS, ADMIN_STAFF, PARENTS_STUDENTS, EXTERNAL_GUESTS),
                    List.of("programme_fete_ecole.pdf"),
                    true, 14, 20, 180, 360),

            new EventTemplate("Formation continue des enseignants",
                    "Session de formation sur les nouvelles pratiques pédagogiques.",
                    List.of("Salle de conférence", "Amphithéâtre"),
                    join(TEACHERS, EXTERNAL_GUESTS),
                    List.of("support_formation.pdf"),
                    false, 9, 17, 180, 240),

            new EventTemplate("Exercice d'évacuation incendie",
                    "Simulation de sécurité obligatoire pour l'ensemble de l'établissement.",
                    List.of("Cour de récréation"),
                    join(ADMIN_STAFF, TEACHERS),
                    List.of("rapport_exercice_evacuation.pdf"),
                    false, 8, 16, 15, 30)
    );

    private static final String[] COLORS = {
            "#1976D2", "#2E7D32", "#EF6C00", "#8E24AA", "#C2185B",
            "#00838F", "#F9A825", "#5E35B1", "#D32F2F", "#4CAF50",
            "#FF9800", "#9C27B0", "#00BCD4", "#E91E63", "#3F51B5"
    };

    @SafeVarargs
    private static List<String> join(List<String>... pools) {
        List<String> merged = new ArrayList<>();
        for (List<String> pool : pools) {
            merged.addAll(pool);
        }
        return merged;
    }

    public CalendarService() {
        initMockData();
    }

    private void initMockData() {
        events.clear();
        idGenerator.set(1L);

        LocalDate now = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(now);
        int daysInMonth = currentMonth.lengthOfMonth();

        int targetEvents = 100;
        int generated = 0;
        int attempts = 0;
        int maxAttempts = targetEvents * 5;

        while (generated < targetEvents && attempts < maxAttempts) {
            attempts++;
            LocalDate date = currentMonth.atDay(1 + random.nextInt(daysInMonth));
            boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;

            EventTemplate template = pickTemplate(isWeekend);
            if (template == null) {
                continue;
            }

            events.add(generateEventForDate(date, template));
            generated++;
        }

        log.info("Generated {} events for month {}", events.size(), currentMonth);
    }

    private EventTemplate pickTemplate(boolean isWeekend) {
        List<EventTemplate> eligible = TEMPLATES.stream()
                .filter(t -> !isWeekend || t.weekendFriendly())
                .collect(Collectors.toList());
        return eligible.isEmpty() ? null : eligible.get(random.nextInt(eligible.size()));
    }

    private CalendarEventDto generateEventForDate(LocalDate date, EventTemplate template) {
        int hourRange = Math.max(1, template.endHourExclusive() - template.startHour());
        int hour = template.startHour() + random.nextInt(hourRange);
        int minute = random.nextInt(4) * 15; // 0,15,30,45
        LocalTime startTime = LocalTime.of(hour, minute);

        int durationSpan = Math.max(0, template.maxDurationMinutes() - template.minDurationMinutes());
        int duration = template.minDurationMinutes() + (durationSpan >= 15 ? random.nextInt(durationSpan / 15 + 1) * 15 : 0);
        LocalTime endTime = startTime.plusMinutes(duration);

        boolean allDay = random.nextDouble() < 0.05;

        String location = template.locations().get(random.nextInt(template.locations().size()));
        String colorHex = COLORS[random.nextInt(COLORS.length)];

        CalendarEventDto.EventCategory[] categories = CalendarEventDto.EventCategory.values();
        IEnumTimeSlotStatus.Types[] statuses = IEnumTimeSlotStatus.Types.values();
        CalendarEventDto.EventCategory category = categories[random.nextInt(categories.length)];
        IEnumTimeSlotStatus.Types status = statuses[random.nextInt(statuses.length)];

        // Participants: 2 to 5 drawn from the template's realistic pool
        List<String> pool = new ArrayList<>(template.participantPool());
        Collections.shuffle(pool, random);
        int numParticipants = Math.min(pool.size(), 2 + random.nextInt(4));
        List<String> participants = new ArrayList<>(pool.subList(0, numParticipants));

        // Reminders: realistic offsets, 0 to 2, no duplicates
        List<String> allReminders = List.of("15 minutes avant", "1 heure avant", "1 jour avant", "1 semaine avant");
        int numReminders = random.nextInt(3);
        List<String> reminders = new ArrayList<>();
        for (int i = 0; i < numReminders; i++) {
            String reminder = allReminders.get(random.nextInt(allReminders.size()));
            if (!reminders.contains(reminder)) {
                reminders.add(reminder);
            }
        }

        // Documents drawn from the template's realistic pool
        List<String> docPool = new ArrayList<>(template.documentPool());
        Collections.shuffle(docPool, random);
        int numDocs = docPool.isEmpty() ? 0 : random.nextInt(docPool.size() + 1);
        List<String> documents = new ArrayList<>(docPool.subList(0, numDocs));

        LocalDateTime startDateTime = LocalDateTime.of(date, allDay ? LocalTime.of(0, 0) : startTime);
        LocalDateTime endDateTime = allDay ? LocalDateTime.of(date, LocalTime.of(23, 59)) : LocalDateTime.of(date, endTime);

        return CalendarEventDto.builder()
                .id(idGenerator.getAndIncrement())
                .title(template.title() + " – " + String.format("%02d/%02d", date.getDayOfMonth(), date.getMonthValue()))
                .description(template.description())
                .startTime(startDateTime)
                .endTime(endDateTime)
                .allDay(allDay)
                .location(location)
                .color(colorHex)
                .participants(participants)
                .reminders(reminders)
                .documents(documents)
                .category(category)
                .status(status)
                .createdBy("System")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public List<CalendarEventDto> findAll() {
        return new ArrayList<>(events);
    }

    public List<CalendarEventDto> findByMonth(int year, int month) {
        return events.stream()
                .filter(e -> e.getStartTime().getYear() == year && e.getStartTime().getMonth().getValue() == month)
                .collect(Collectors.toList());
    }

    public Optional<CalendarEventDto> findById(Long id) {
        return events.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public CalendarEventDto save(CalendarEventDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            dto.setCreatedAt(LocalDateTime.now());
            dto.setUpdatedAt(LocalDateTime.now());
            events.add(dto);
        } else {
            Optional<CalendarEventDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = events.indexOf(existing.get());
                dto.setUpdatedAt(LocalDateTime.now());
                events.set(index, dto);
            } else {
                throw new RuntimeException("Event not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        events.removeIf(e -> e.getId().equals(id));
    }
}