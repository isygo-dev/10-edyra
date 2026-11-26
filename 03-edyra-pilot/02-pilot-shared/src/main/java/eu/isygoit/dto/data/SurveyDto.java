package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumQuestionType;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyDto extends SurveyMinDto {

    private String description;
    private List<String> targetProfiles;

    @Builder.Default
    private List<SurveyQuestionDto> surveyQuestions = new ArrayList<>();

    @Builder.Default
    private List<QuestionResultDto> results = new ArrayList<>();


    @Data
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionResultDto {
        private Long questionId;
        private String questionText;
        private IEnumQuestionType.Types type;
        private int responseCount;
        private Double averageRating;
        private List<RatingDistribution> distribution;
        private List<ChoiceDistribution> choiceDistribution;
        private List<String> sampleTexts;
    }

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RatingDistribution {
        private int rating;
        private int count;
    }

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChoiceDistribution {
        private String option;
        private int count;
    }
}