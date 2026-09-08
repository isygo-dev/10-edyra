package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumQuestionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SurveyService {

    private final List<SurveyDto> mockData = new ArrayList<>();
    private long nextId = 1L;

    public SurveyService() {
        initMockData();
    }

    private void initMockData() {
        String[] titles = {
                "Climat scolaire - 2026",
                "Satisfaction des familles",
                "Evaluation des services",
                "Qualité de vie au travail"
        };
        String[] descriptions = {
                "Enquête annuelle sur le climat scolaire (élèves, enseignants, parents).",
                "Recueil de l'avis des familles sur la communication et l'accompagnement.",
                "Evaluation des services administratifs et de la restauration.",
                "Satisfaction des personnels enseignants et administratifs."
        };
        String[][] targetProfiles = {
                {"FAMILY", "TEACHER", "STAFF"},
                {"FAMILY"},
                {"STAFF"},
                {"TEACHER", "STAFF"}
        };
        String[] statuses = {"ACTIVE", "CLOSED", "DRAFT", "CLOSED"};

        // Build questions for each survey
        List<List<SurveyDto.QuestionDto>> questionsList = new ArrayList<>();

        // Survey 1: Climat scolaire
        questionsList.add(List.of(
                SurveyDto.QuestionDto.builder().id(1L).text("Notez la qualité des relations entre élèves.").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(2L).text("Notez la qualité des relations élèves-enseignants.").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(3L).text("Que pensez-vous des installations sportives ?").type(IEnumQuestionType.Types.TEXT).options(null).required(false).build()
        ));

        // Survey 2: Familles
        questionsList.add(List.of(
                SurveyDto.QuestionDto.builder().id(4L).text("Etes-vous satisfait de la communication avec l'établissement ?").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(5L).text("Comment évaluez-vous l'accompagnement de votre enfant ?").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(6L).text("Souhaitez-vous des améliorations ? (détail)").type(IEnumQuestionType.Types.TEXT).options(null).required(false).build()
        ));

        // Survey 3: Services
        questionsList.add(List.of(
                SurveyDto.QuestionDto.builder().id(7L).text("Qualité de la restauration scolaire.").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(8L).text("Qualité de l'accueil administratif.").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(9L).text("Quel service devrait être amélioré en priorité ?").type(IEnumQuestionType.Types.CHOICE).options(List.of("Restauration", "Accueil", "Infirmerie", "Autre")).required(true).build()
        ));

        // Survey 4: Personnel
        questionsList.add(List.of(
                SurveyDto.QuestionDto.builder().id(10L).text("Etes-vous satisfait de l'ambiance générale ?").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(11L).text("Avez-vous les moyens de travailler sereinement ?").type(IEnumQuestionType.Types.RATING).options(null).required(true).build(),
                SurveyDto.QuestionDto.builder().id(12L).text("Propositions d'amélioration").type(IEnumQuestionType.Types.TEXT).options(null).required(false).build()
        ));

        Random rand = new Random(987L);

        for (int i = 0; i < titles.length; i++) {
            LocalDateTime start = LocalDateTime.now().minusDays(rand.nextInt(20) + 5);
            SurveyDto survey = SurveyDto.builder()
                    .id(nextId++)
                    .title(titles[i])
                    .description(descriptions[i])
                    .status(statuses[i])
                    .targetProfiles(Arrays.asList(targetProfiles[i]))
                    .startDate(start)
                    .endDate(start.plusDays(rand.nextInt(15) + 10))
                    .questions(questionsList.get(i))
                    .totalResponses(rand.nextInt(50) + 10)
                    .build();

            // Generate results (mock)
            List<SurveyDto.QuestionResultDto> results = new ArrayList<>();
            for (SurveyDto.QuestionDto q : survey.getQuestions()) {
                SurveyDto.QuestionResultDto result = SurveyDto.QuestionResultDto.builder()
                        .questionId(q.getId())
                        .questionText(q.getText())
                        .type(q.getType())
                        .responseCount(survey.getTotalResponses())
                        .build();

                if (IEnumQuestionType.Types.RATING.equals(q.getType())) {
                    // Generate rating distribution (1-5)
                    List<SurveyDto.RatingDistribution> dist = new ArrayList<>();
                    int total = survey.getTotalResponses();
                    int remaining = total;
                    for (int rating = 5; rating >= 1; rating--) {
                        int count;
                        if (rating == 1) count = remaining;
                        else {
                            count = (int) (remaining * (0.1 + rand.nextDouble() * 0.3));
                            remaining -= count;
                        }
                        dist.add(SurveyDto.RatingDistribution.builder().rating(rating).count(count).build());
                    }
                    result.setDistribution(dist);
                    // average
                    double sum = 0;
                    for (SurveyDto.RatingDistribution d : dist) {
                        sum += d.getRating() * d.getCount();
                    }
                    result.setAverageRating(sum / total);
                } else if ("CHOICE".equals(q.getType())) {
                    List<SurveyDto.ChoiceDistribution> choices = new ArrayList<>();
                    for (String option : q.getOptions()) {
                        int count = rand.nextInt(survey.getTotalResponses() / 3) + 1;
                        choices.add(SurveyDto.ChoiceDistribution.builder().option(option).count(count).build());
                    }
                    result.setChoiceDistribution(choices);
                } else {
                    // TEXT: sample responses
                    List<String> texts = new ArrayList<>();
                    for (int j = 0; j < Math.min(5, survey.getTotalResponses()); j++) {
                        texts.add("Réponse texte " + (j + 1) + " pour la question " + q.getId());
                    }
                    result.setSampleTexts(texts);
                }
                results.add(result);
            }
            survey.setResults(results);
            mockData.add(survey);
        }
    }

    public List<SurveyDto> findAll() {
        return new ArrayList<>(mockData);
    }

    public Optional<SurveyDto> findById(Long id) {
        return mockData.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public SurveyDto save(SurveyDto survey) {
        if (survey.getId() == null) {
            survey.setId(nextId++);
            mockData.add(survey);
        } else {
            findById(survey.getId()).ifPresent(existing -> {
                existing.setTitle(survey.getTitle());
                existing.setDescription(survey.getDescription());
                existing.setStatus(survey.getStatus());
                existing.setTargetProfiles(survey.getTargetProfiles());
                existing.setStartDate(survey.getStartDate());
                existing.setEndDate(survey.getEndDate());
                existing.setQuestions(survey.getQuestions());
                existing.setTotalResponses(survey.getTotalResponses());
                // Keep results?
            });
        }
        return survey;
    }

    public void deleteById(Long id) {
        mockData.removeIf(s -> s.getId().equals(id));
    }

    public List<SurveyDto> filter(String status, String targetProfile, LocalDateTime from, LocalDateTime to) {
        return mockData.stream()
                .filter(s -> status == null || s.getStatus().equals(status))
                .filter(s -> targetProfile == null || s.getTargetProfiles().contains(targetProfile))
                .filter(s -> from == null || !s.getStartDate().isBefore(from))
                .filter(s -> to == null || !s.getEndDate().isAfter(to))
                .collect(Collectors.toList());
    }

    // Statistics
    public long getTotalSurveys() {
        return mockData.size();
    }

    public long getActiveSurveys() {
        return mockData.stream().filter(s -> "ACTIVE".equals(s.getStatus())).count();
    }

    public long getClosedSurveys() {
        return mockData.stream().filter(s -> "CLOSED".equals(s.getStatus())).count();
    }

    public double getAverageResponseRate() {
        // Simplified: average totalResponses / (some population)
        return mockData.stream().mapToInt(SurveyDto::getTotalResponses).average().orElse(0);
    }

    public List<String> getAvailableStatuses() {
        return Arrays.asList("DRAFT", "ACTIVE", "CLOSED");
    }

    public List<String> getAvailableProfiles() {
        return Arrays.asList("FAMILY", "TEACHER", "STAFF");
    }
}