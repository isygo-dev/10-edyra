package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.MessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MessageMockService {

    private final List<MessageDto> mockData = new ArrayList<>();
    private long nextId = 1L;

    public MessageMockService() {
        initMockData();
    }

    private void initMockData() {
        String[] titles = {
                "Réunion parents-professeurs",
                "Fermeture exceptionnelle",
                "Vaccination en établissement",
                "Information sur les bourses",
                "Résultats du premier trimestre",
                "Appel aux dons pour le téléthon",
                "Programme des sorties scolaires"
        };
        String[] contents = {
                "La réunion annuelle aura lieu le 15 mars à 18h. Veuillez confirmer votre présence.",
                "L'établissement sera fermé le 2 mai en raison d'une journée pédagogique.",
                "Une campagne de vaccination contre la grippe est organisée le 20 avril.",
                "Les dossiers de bourse sont à déposer avant le 31 mars.",
                "Les résultats du premier trimestre sont disponibles dans l'espace élèves.",
                "Nous sollicitons votre générosité pour le téléthon qui aura lieu le 12 juin.",
                "Les sorties scolaires du second semestre sont planifiées. Consultez le programme."
        };
        String[] senders = {"Direction", "Vie scolaire", "Infirmerie", "Secrétariat"};
        String[] priorities = {"HIGH", "MEDIUM", "LOW"};
        String[] types = {"INFO", "ALERT", "ANNOUNCEMENT"};
        String[] statuses = {"SENT", "SENT", "DRAFT", "ARCHIVED"};
        String[][] profiles = {
                {"FAMILY", "TEACHER"},
                {"TEACHER"},
                {"STAFF"},
                {"FAMILY", "STAFF"},
                {"TEACHER", "STAFF"},
                {"FAMILY", "TEACHER", "STAFF"},
                {"FAMILY"}
        };
        String[][] levels = {
                {"3A", "4B"},
                {},
                {},
                {"Terminale S", "Terminale ES"},
                {"3A", "3B", "4A", "4B"},
                {},
                {"3A", "3B", "4A", "4B", "5A", "5B", "Terminale S", "Terminale ES"}
        };
        String[][] classes = {
                {"3A", "4B"},
                {},
                {},
                {"Terminale S", "Terminale ES"},
                {"3A", "3B", "4A", "4B"},
                {},
                {"3A", "3B", "4A", "4B", "5A", "5B", "Terminale S", "Terminale ES"}
        };
        int[][] recipients = {
                {45, 30},
                {60, 10},
                {20, 5},
                {80, 60},
                {150, 90},
                {200, 120},
                {120, 80}
        };

        Random rand = new Random(789L);

        for (int i = 0; i < titles.length; i++) {
            LocalDateTime send = LocalDateTime.now().minusDays(rand.nextInt(30) + 1);
            MessageDto msg = MessageDto.builder()
                    .id(nextId++)
                    .title(titles[i])
                    .content(contents[i])
                    .sender(senders[rand.nextInt(senders.length)])
                    .sendDate(send)
                    .expiryDate(send.plusDays(rand.nextInt(20) + 5))
                    .priority(priorities[rand.nextInt(priorities.length)])
                    .type(types[rand.nextInt(types.length)])
                    .status(statuses[rand.nextInt(statuses.length)])
                    .targetProfiles(Arrays.asList(profiles[i]))
                    .targetLevels(Arrays.asList(levels[i]))
                    .targetClasses(Arrays.asList(classes[i]))
                    .totalRecipients(recipients[i][0])
                    .readCount(recipients[i][1])
                    .attachments(new ArrayList<>())
                    .build();

            // Generate mock receipts
            List<MessageDto.ReceiptDto> receipts = new ArrayList<>();
            String[] names = {"Alice Dupont", "Marc Lefevre", "Sophie Martin", "Jean Petit", "Marie Dubois",
                    "Pierre Durand", "Julie Lambert", "Nicolas Moreau", "Catherine Lefebvre", "Fabien Roux"};
            for (int j = 0; j < Math.min(10, msg.getTotalRecipients()); j++) {
                boolean read = j < msg.getReadCount();
                receipts.add(MessageDto.ReceiptDto.builder()
                        .recipientName(names[j % names.length])
                        .recipientProfile(msg.getTargetProfiles().get(j % msg.getTargetProfiles().size()))
                        .read(read)
                        .readDate(read ? send.plusMinutes(rand.nextInt(1440)) : null)
                        .build());
            }
            msg.setReceipts(receipts);
            mockData.add(msg);
        }
    }

    public List<MessageDto> findAll() {
        return new ArrayList<>(mockData);
    }

    public Optional<MessageDto> findById(Long id) {
        return mockData.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    public MessageDto save(MessageDto message) {
        if (message.getId() == null) {
            message.setId(nextId++);
            mockData.add(message);
        } else {
            findById(message.getId()).ifPresent(existing -> {
                existing.setTitle(message.getTitle());
                existing.setContent(message.getContent());
                existing.setSender(message.getSender());
                existing.setSendDate(message.getSendDate());
                existing.setExpiryDate(message.getExpiryDate());
                existing.setPriority(message.getPriority());
                existing.setType(message.getType());
                existing.setStatus(message.getStatus());
                existing.setTargetProfiles(message.getTargetProfiles());
                existing.setTargetLevels(message.getTargetLevels());
                existing.setTargetClasses(message.getTargetClasses());
                existing.setTotalRecipients(message.getTotalRecipients());
                existing.setReadCount(message.getReadCount());
                existing.setAttachments(message.getAttachments());
                existing.setReceipts(message.getReceipts());
            });
        }
        return message;
    }

    public void deleteById(Long id) {
        mockData.removeIf(m -> m.getId().equals(id));
    }

    public List<MessageDto> filter(String status, String priority, String type, LocalDateTime from, LocalDateTime to) {
        return mockData.stream()
                .filter(m -> status == null || m.getStatus().equals(status))
                .filter(m -> priority == null || m.getPriority().equals(priority))
                .filter(m -> type == null || m.getType().equals(type))
                .filter(m -> from == null || !m.getSendDate().isBefore(from))
                .filter(m -> to == null || !m.getSendDate().isAfter(to))
                .collect(Collectors.toList());
    }

    // Statistics
    public long getTotalMessages() {
        return mockData.size();
    }

    public long getSentMessages() {
        return mockData.stream().filter(m -> "SENT".equals(m.getStatus())).count();
    }

    public long getDraftMessages() {
        return mockData.stream().filter(m -> "DRAFT".equals(m.getStatus())).count();
    }

    public long getArchivedMessages() {
        return mockData.stream().filter(m -> "ARCHIVED".equals(m.getStatus())).count();
    }

    public double getAverageReadRate() {
        return mockData.stream()
                .filter(m -> "SENT".equals(m.getStatus()))
                .mapToDouble(MessageDto::getReadRate)
                .average()
                .orElse(0);
    }

    public List<String> getAvailableStatuses() {
        return Arrays.asList("DRAFT", "SENT", "ARCHIVED");
    }

    public List<String> getAvailablePriorities() {
        return Arrays.asList("HIGH", "MEDIUM", "LOW");
    }

    public List<String> getAvailableTypes() {
        return Arrays.asList("INFO", "ALERT", "ANNOUNCEMENT");
    }

    public List<String> getAvailableProfiles() {
        return Arrays.asList("FAMILY", "TEACHER", "STAFF");
    }

    public List<String> getAvailableLevels() {
        return Arrays.asList("3A", "3B", "4A", "4B", "5A", "5B", "Terminale S", "Terminale ES");
    }

    public List<String> getAvailableClasses() {
        return Arrays.asList("3A", "3B", "4A", "4B", "5A", "5B", "Terminale S", "Terminale ES");
    }
}