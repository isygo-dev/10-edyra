package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumQuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyDto {
    private Long id;
    private String title;
    private String description;
    private String status; // DRAFT, ACTIVE, CLOSED
    private List<String> targetProfiles; // FAMILY, TEACHER, STAFF
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    @Builder.Default
    private List<QuestionDto> questions = new ArrayList<>();
    private int totalResponses;

    // Aggregated results (computed)
    private List<QuestionResultDto> results = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionDto {

        private Long id;
        private String text;
        private IEnumQuestionType.Types type; // RATING, TEXT, CHOICE
        private List<String> options; // for CHOICE type
        private boolean required;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerDto {
        private Long questionId;
        private String respondentProfile; // FAMILY, TEACHER, STAFF
        private String respondentId; // maybe anonymized
        private String value; // for TEXT or CHOICE, or rating as string
        private LocalDateTime submittedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionResultDto {

        private Long questionId;
        private String questionText;
        private IEnumQuestionType.Types type;
        private int responseCount;
        // For RATING
        private Double averageRating;
        private List<RatingDistribution> distribution; // rating value (1-5) -> count
        // For CHOICE
        private List<ChoiceDistribution> choiceDistribution; // option -> count
        // For TEXT
        private List<String> sampleTexts; // first 5-10 responses
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RatingDistribution {
        private int rating;
        private int count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChoiceDistribution {
        private String option;
        private int count;
    }
}