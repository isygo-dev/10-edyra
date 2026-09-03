package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.CalendarEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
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

    // Sample data for realistic event generation
    private static final String[] EVENT_TITLES = {
            "Conseil de classe", "Réunion pédagogique", "Examen de Mathématiques",
            "Examen de Français", "Atelier d'orientation", "Sortie scolaire",
            "Réunion parents-professeurs", "Cours de soutien", "Conférence",
            "Tournoi sportif", "Spectacle de fin d'année", "Réunion de direction",
            "Commission de suivi", "Journée portes ouvertes", "Atelier théâtre",
            "Concert", "Exposition de travaux", "Forum des métiers",
            "Compétition inter-classes", "Fête de l'école"
    };

    private static final String[] EVENT_DESCRIPTIONS = {
            "Réunion trimestrielle avec les parents",
            "Préparation des conseils de classe",
            "Évaluation des compétences en mathématiques",
            "Épreuve de français du troisième trimestre",
            "Information sur les filières de l'enseignement supérieur",
            "Visite du musée d'histoire naturelle",
            "Échanges sur la progression des élèves",
            "Séance de remédiation en mathématiques",
            "Intervention d'un professionnel sur les métiers",
            "Tournoi de football inter-classes",
            "Représentation des élèves en musique",
            "Réunion de l'équipe de direction",
            "Suivi des élèves en difficulté",
            "Présentation de l'établissement aux futurs élèves",
            "Atelier d'expression théâtrale",
            "Concert de la chorale de l'école",
            "Exposition des travaux des élèves en arts plastiques",
            "Présentation des métiers par des professionnels",
            "Compétition de basket-ball",
            "Fête de fin d'année avec les élèves"
    };

    private static final String[] LOCATIONS = {
            "Salle de réunion A", "Salle 101", "Salle 102", "Amphithéâtre",
            "Salle des professeurs", "Salle de conférence", "Terrain de sport",
            "Musée", "Bibliothèque", "Laboratoire", "Salle de musique",
            "Salle d'arts plastiques", "Cour de récréation"
    };

    private static final String[] COLORS = {
            "#1976D2", "#2E7D32", "#EF6C00", "#8E24AA", "#C2185B",
            "#00838F", "#F9A825", "#5E35B1", "#D32F2F", "#4CAF50",
            "#FF9800", "#9C27B0", "#00BCD4", "#E91E63", "#3F51B5"
    };

    public CalendarService() {
        initMockData();
    }

    private void initMockData() {
        // Keep existing mock events (if any) – we'll generate fresh events for the current month.
        // Clear existing to avoid duplicates, but we'll just generate all new.
        events.clear();
        idGenerator.set(1L);

        LocalDate now = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(now);
        int daysInMonth = currentMonth.lengthOfMonth();

        // Generate 100 events in the current month
        int targetEvents = 100;
        int eventsPerDay = targetEvents / daysInMonth;
        int extra = targetEvents % daysInMonth;

        for (int day = 1; day <= daysInMonth; day++) {
            int count = eventsPerDay + (day <= extra ? 1 : 0);
            LocalDate date = currentMonth.atDay(day);

            for (int i = 0; i < count; i++) {
                // Generate event for this day
                CalendarEventDto event = generateEventForDate(date);
                events.add(event);
            }
        }

        // Ensure we have exactly 100 events (or near)
        log.info("Generated {} events for month {}", events.size(), currentMonth);
    }

    private CalendarEventDto generateEventForDate(LocalDate date) {
        // Random time between 8:00 and 19:00
        int hour = 8 + random.nextInt(11); // 8-18
        int minute = random.nextInt(4) * 15; // 0,15,30,45
        LocalTime startTime = LocalTime.of(hour, minute);
        LocalTime endTime = startTime.plusMinutes(30 + random.nextInt(6) * 30); // 30-180 min

        // All-day event with 10% probability
        boolean allDay = random.nextDouble() < 0.1;

        // Pick random title, description, location
        int titleIdx = random.nextInt(EVENT_TITLES.length);
        int descIdx = random.nextInt(EVENT_DESCRIPTIONS.length);
        int locIdx = random.nextInt(LOCATIONS.length);
        int colorIdx = random.nextInt(COLORS.length);

        // Random category and status
        CalendarEventDto.EventCategory[] categories = CalendarEventDto.EventCategory.values();
        CalendarEventDto.EventStatus[] statuses = CalendarEventDto.EventStatus.values();
        CalendarEventDto.EventCategory category = categories[random.nextInt(categories.length)];
        CalendarEventDto.EventStatus status = statuses[random.nextInt(statuses.length)];

        // Participants: 1 to 5 random names
        int numParticipants = 1 + random.nextInt(5);
        List<String> participants = new ArrayList<>();
        for (int i = 0; i < numParticipants; i++) {
            participants.add("Participant " + (char) ('A' + random.nextInt(26)));
        }

        // Reminders: 0 to 2
        int numReminders = random.nextInt(3);
        List<String> reminders = new ArrayList<>();
        if (numReminders > 0) {
            reminders.add("15 minutes before");
            if (numReminders > 1) {
                reminders.add("1 hour before");
            }
        }

        // Documents: 0 to 2
        int numDocs = random.nextInt(3);
        List<String> documents = new ArrayList<>();
        if (numDocs > 0) {
            documents.add("document_" + (idGenerator.get()) + ".pdf");
            if (numDocs > 1) {
                documents.add("annexe_" + (idGenerator.get()) + ".pdf");
            }
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, allDay ? LocalTime.of(0, 0) : startTime);
        LocalDateTime endDateTime = allDay ? LocalDateTime.of(date, LocalTime.of(23, 59)) : LocalDateTime.of(date, endTime);

        // For all-day events, we set the time to 00:00-23:59, but we might want to keep them as dates only.
        // We'll keep as LocalDateTime for simplicity.

        return CalendarEventDto.builder()
                .id(idGenerator.getAndIncrement())
                .title(EVENT_TITLES[titleIdx] + " - " + (idGenerator.get() % 100))
                .description(EVENT_DESCRIPTIONS[descIdx])
                .startTime(startDateTime)
                .endTime(endDateTime)
                .allDay(allDay)
                .location(LOCATIONS[locIdx])
                .color(COLORS[colorIdx])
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