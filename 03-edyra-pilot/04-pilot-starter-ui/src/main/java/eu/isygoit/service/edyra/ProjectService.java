package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectDto.MilestoneDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProjectService {

    private final List<ProjectDto> mockData = new ArrayList<>();
    private long nextId = 1L;

    public ProjectService() {
        initMockData();
    }

    private void initMockData() {
        Random rand = new Random(123L);
        String[] names = {
                "Rénovation des salles de sciences",
                "Projet numérique éducatif",
                "Création d’un jardin pédagogique",
                "Mise en place du dispositif ULIS",
                "Extension du CDI",
                "Formation des enseignants au bien-être",
                "Projet interdisciplinaire 2026",
                "Amélioration de la cantine scolaire"
        };
        String[] statuses = {"PLANNED", "IN_PROGRESS", "COMPLETED", "ON_HOLD"};
        String[] responsibles = {"M. Dupont", "Mme Martin", "M. Lefevre", "Mme Dubois", "M. Petit"};

        for (int i = 0; i < names.length; i++) {
            String status = statuses[rand.nextInt(statuses.length)];
            LocalDate start = LocalDate.now().minusMonths(rand.nextInt(18));
            LocalDate end = start.plusMonths(6 + rand.nextInt(12));
            int progress = status.equals("COMPLETED") ? 100 : rand.nextInt(90);

            List<MilestoneDto> milestones = new ArrayList<>();
            int milestoneCount = 2 + rand.nextInt(4);
            for (int j = 0; j < milestoneCount; j++) {
                milestones.add(MilestoneDto.builder()
                        .name("Jalon " + (j + 1))
                        .dueDate(start.plusMonths((j + 1) * (end.getMonthValue() - start.getMonthValue()) / milestoneCount))
                        .completed(rand.nextBoolean() && progress > 30)
                        .description("Description du jalon " + (j + 1))
                        .build());
            }

            ProjectDto project = ProjectDto.builder()
                    .id(nextId++)
                    .name(names[i])
                    .description("Description du projet " + names[i])
                    .startDate(start)
                    .endDate(end)
                    .budget(10000 + rand.nextDouble() * 50000)
                    .status(status)
                    .progress(progress)
                    .responsible(responsibles[rand.nextInt(responsibles.length)])
                    .milestones(milestones)
                    .build();

            // sync progress with milestones (if we want to override)
            // project.updateProgressFromMilestones();

            mockData.add(project);
        }
    }

    public List<ProjectDto> findAll() {
        return new ArrayList<>(mockData);
    }

    public Optional<ProjectDto> findById(Long id) {
        return mockData.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public ProjectDto save(ProjectDto project) {
        if (project.getId() == null) {
            project.setId(nextId++);
            mockData.add(project);
        } else {
            findById(project.getId()).ifPresent(existing -> {
                existing.setName(project.getName());
                existing.setDescription(project.getDescription());
                existing.setStartDate(project.getStartDate());
                existing.setEndDate(project.getEndDate());
                existing.setBudget(project.getBudget());
                existing.setStatus(project.getStatus());
                existing.setProgress(project.getProgress());
                existing.setResponsible(project.getResponsible());
                existing.setMilestones(project.getMilestones());
            });
        }
        return project;
    }

    public void deleteById(Long id) {
        mockData.removeIf(p -> p.getId().equals(id));
    }

    public List<ProjectDto> filter(String status, String responsible, LocalDate from, LocalDate to) {
        return mockData.stream()
                .filter(p -> status == null || p.getStatus().equals(status))
                .filter(p -> responsible == null || p.getResponsible().equals(responsible))
                .filter(p -> from == null || !p.getStartDate().isBefore(from))
                .filter(p -> to == null || !p.getEndDate().isAfter(to))
                .collect(Collectors.toList());
    }

    // Statistics
    public long getTotalProjects() {
        return mockData.size();
    }

    public double getTotalBudget() {
        return mockData.stream().mapToDouble(ProjectDto::getBudget).sum();
    }

    public double getAverageProgress() {
        return mockData.stream().mapToInt(ProjectDto::getProgress).average().orElse(0);
    }

    public long getCompletedProjects() {
        return mockData.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
    }

    public long getInProgressProjects() {
        return mockData.stream().filter(p -> "IN_PROGRESS".equals(p.getStatus())).count();
    }

    public List<String> getAvailableStatuses() {
        return Arrays.asList("PLANNED", "IN_PROGRESS", "COMPLETED", "ON_HOLD");
    }

    public List<String> getAvailableResponsibles() {
        return mockData.stream().map(ProjectDto::getResponsible).distinct().sorted().collect(Collectors.toList());
    }
}