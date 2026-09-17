package eu.isygoit.service.edyra;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class ParentMockService implements ParentFacadeServiceApi {

    private final List<ParentDto> parents = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    private final Map<Long, Map<Long, byte[]>> multiFileStorage = new HashMap<>();
    private final Map<Long, List<ParentLinkedFileDto>> multiFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> singleFileContent = new HashMap<>();
    private final Map<Long, ParentLinkedFileDto> singleFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> imageContent = new HashMap<>();
    private final Map<Long, ParentLinkedFileDto> imageMetadata = new HashMap<>();

    public ParentMockService() {
        initMockData();
    }

    private void initMockData() {
        long id = 1L;

        parents.add(parent(id++, "PRT-00001", "Mohamed",   "Trabelsi",  IEnumGender.Types.MALE,   "Engineer",             "Tunisie Telecom",    "Tunis",     "1001", "+216 98 111 222", "mohamed.trabelsi@example.com"));
        parents.add(parent(id++, "PRT-00002", "Leila",     "Trabelsi",  IEnumGender.Types.FEMALE, "Teacher",              "Lycée Carnot",       "Tunis",     "1001", "+216 22 333 444", "leila.trabelsi@example.com"));
        parents.add(parent(id++, "PRT-00003", "Karim",     "Ben Salah", IEnumGender.Types.MALE,   "Doctor",               "Hôpital Charles",    "Sfax",      "3000", "+216 98 555 111", "karim.bensalah@example.com"));
        parents.add(parent(id++, "PRT-00004", "Samira",    "Ben Salah", IEnumGender.Types.FEMALE, "Pharmacist",           "Pharmacie Centrale", "Sfax",      "3000", "+216 98 555 222", "samira.bensalah@example.com"));
        parents.add(parent(id++, "PRT-00005", "Ahmed",     "Ben Amor",  IEnumGender.Types.MALE,   "Civil Servant",        "Ministère",          "Sousse",    "4000", "+216 71 555 666", "ahmed.benamor@example.com"));
        parents.add(parent(id++, "PRT-00006", "Fatma",     "Ben Amor",  IEnumGender.Types.FEMALE, "Nurse",                "CHU Sousse",         "Sousse",    "4000", "+216 73 555 777", "fatma.benamor@example.com"));
        parents.add(parent(id++, "PRT-00007", "Ridha",     "Khelifi",   IEnumGender.Types.MALE,   "Accountant",           "Deloitte Tunisie",   "Ariana",    "2080", "+216 70 555 888", "ridha.khelifi@example.com"));
        parents.add(parent(id++, "PRT-00008", "Nadia",     "Khelifi",   IEnumGender.Types.FEMALE, "Architect",            "Freelance",          "Ariana",    "2080", "+216 70 555 999", "nadia.khelifi@example.com"));
        parents.add(parent(id++, "PRT-00009", "Hichem",    "Gharbi",    IEnumGender.Types.MALE,   "Bank Manager",         "BIAT",               "Nabeul",    "8000", "+216 72 555 111", "hichem.gharbi@example.com"));
        parents.add(parent(id++, "PRT-00010", "Ines",      "Gharbi",    IEnumGender.Types.FEMALE, "Marketing Manager",    "Orange Tunisie",     "Nabeul",    "8000", "+216 72 555 222", "ines.gharbi@example.com"));
        parents.add(parent(id++, "PRT-00011", "Anis",      "Mansouri",  IEnumGender.Types.MALE,   "Software Engineer",    "Vermeg",             "Tunis",     "1053", "+216 71 555 333", "anis.mansouri@example.com"));
        parents.add(parent(id++, "PRT-00012", "Yosra",     "Mansouri",  IEnumGender.Types.FEMALE, "HR Manager",           "Sagemcom",           "Tunis",     "1053", "+216 71 555 444", "yosra.mansouri@example.com"));
        parents.add(parent(id++, "PRT-00013", "Nizar",     "Ferchichi", IEnumGender.Types.MALE,   "Firefighter",          "Protection Civile",  "Bizerte",   "7000", "+216 72 555 555", "nizar.ferchichi@example.com"));
        parents.add(parent(id++, "PRT-00014", "Rym",       "Ferchichi", IEnumGender.Types.FEMALE, "Dentist",              "Cabinet privé",      "Bizerte",   "7000", "+216 72 555 666", "rym.ferchichi@example.com"));
        parents.add(parent(id++, "PRT-00015", "Walid",     "Ayari",     IEnumGender.Types.MALE,   "Factory Manager",      "SOTUVER",            "Gabès",     "6000", "+216 75 555 777", "walid.ayari@example.com"));
        parents.add(parent(id++, "PRT-00016", "Salma",     "Ayari",     IEnumGender.Types.FEMALE, "Doctor",               "Clinique Gabès",     "Gabès",     "6000", "+216 75 555 888", "salma.ayari@example.com"));
        parents.add(parent(id++, "PRT-00017", "Moez",      "Bouazizi",  IEnumGender.Types.MALE,   "Entrepreneur",         "Startup TN",         "Monastir",  "5000", "+216 73 555 999", "moez.bouazizi@example.com"));
        parents.add(parent(id++, "PRT-00018", "Hela",      "Bouazizi",  IEnumGender.Types.FEMALE, "Lawyer",               "Cabinet Me Hela",    "Monastir",  "5000", "+216 73 555 000", "hela.bouazizi@example.com"));
        parents.add(parent(id++, "PRT-00019", "Slim",      "Chaabane",  IEnumGender.Types.MALE,   "Pilot",                "Tunisair",           "Tunis",     "2035", "+216 71 555 123", "slim.chaabane@example.com"));
        parents.add(parent(id++, "PRT-00020", "Amel",      "Chaabane",  IEnumGender.Types.FEMALE, "Professor",            "Université Tunis",   "Tunis",     "2035", "+216 71 555 456", "amel.chaabane@example.com"));

        idGenerator.set(id);

        parents.forEach(p -> {
            multiFileStorage.put(p.getId(), new HashMap<>());
            multiFileMetadata.put(p.getId(), new ArrayList<>());
        });
    }

    private ParentDto parent(long id, String code, String firstName, String lastName,
                             IEnumGender.Types gender, String occupation, String employer,
                             String city, String postalCode, String phone, String email) {
        return ParentDto.builder()
                .id(id)
                .code(code)
                .active(true)
                .additionalFiles(new ArrayList<>())
                .firstName(firstName)
                .lastName(lastName)
                .gender(gender)
                .birthDate(LocalDate.of(1975 + (int) (id % 20), 1 + (int) (id % 12), 1 + (int) (id % 28)))
                .nationalId(String.format("%08d", 4512380 + id))
                .nationality("Tunisia")
                .phone(phone)
                .email(email)
                .address((10 + id) + " rue de la République")
                .city(city)
                .postalCode(postalCode)
                .country("Tunisia")
                .occupation(occupation)
                .employer(employer)
                .accountCode("ACC-2024-" + String.format("%05d", id))
                .preferredLanguage(IEnumLanguage.Types.FR)
                .receiveEmailNotifications(true)
                .receiveSmsNotifications(true)
                .receivePushNotifications(true)
                .build();
    }

    // ─── CRUD ────────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<List<ParentMinDto>> findAllList() {
        return ResponseEntity.ok(parents.stream().map(this::toMinDto).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<ParentDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(parents));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentMinDto>> findAll(Integer page, Integer size) {
        return buildPaginatedResponse(parents.stream().map(this::toMinDto).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(parents), page, size);
    }

    @Override
    public ResponseEntity<ParentDto> findById(Long id) {
        return parents.stream().filter(p -> p.getId().equals(id)).findFirst()
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) parents.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ParentDto>> findAllFilteredByCriteria(String criteria, Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(parents), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new HashMap<>();
        criteria.put("code", "String (exact match)");
        criteria.put("active", "Boolean (true/false)");
        criteria.put("firstName", "String (contains)");
        criteria.put("lastName", "String (contains)");
        criteria.put("email", "String (exact match)");
        criteria.put("city", "String (contains)");
        criteria.put("country", "String (exact match)");
        criteria.put("occupation", "String (contains)");
        return ResponseEntity.ok(criteria);
    }

    @Override
    public ResponseEntity<ParentDto> create(ParentDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());
        parents.add(object);
        multiFileStorage.put(object.getId(), new HashMap<>());
        multiFileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<ParentDto>> createBatch(List<ParentDto> objects) {
        List<ParentDto> created = new ArrayList<>();
        for (ParentDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                if (dto.getAdditionalFiles() == null) dto.setAdditionalFiles(new ArrayList<>());
                parents.add(dto);
                multiFileStorage.put(dto.getId(), new HashMap<>());
                multiFileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            }
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<ParentDto> update(Long id, ParentDto object) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        object.setId(id);
        if (object.getAdditionalFiles() == null)
            object.setAdditionalFiles(multiFileMetadata.getOrDefault(id, new ArrayList<>()));
        else multiFileMetadata.put(id, object.getAdditionalFiles());
        if (object.getOriginalFileName() == null)
            object.setOriginalFileName(parents.get(index).getOriginalFileName());
        if (object.getImagePath() == null)
            object.setImagePath(parents.get(index).getImagePath());
        parents.set(index, object);
        return ResponseEntity.ok(object);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        parents.removeIf(p -> p.getId().equals(id));
        multiFileStorage.remove(id);
        multiFileMetadata.remove(id);
        singleFileContent.remove(id);
        singleFileMetadata.remove(id);
        imageContent.remove(id);
        imageMetadata.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean anyRemoved = false;
        for (Long id : ids) {
            if (existsById(id)) {
                parents.removeIf(p -> p.getId().equals(id));
                multiFileStorage.remove(id);
                multiFileMetadata.remove(id);
                singleFileContent.remove(id);
                singleFileMetadata.remove(id);
                imageContent.remove(id);
                imageMetadata.remove(id);
                anyRemoved = true;
            }
        }
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ─── Multi-file ──────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        files.remove(fileId);
        List<ParentLinkedFileDto> meta = multiFileMetadata.get(parentId);
        if (meta != null) meta.removeIf(f -> f.getId().equals(fileId));
        ParentDto parent = findById(parentId).getBody();
        if (parent != null && parent.getAdditionalFiles() != null)
            parent.getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        ParentLinkedFileDto meta = multiFileMetadata.getOrDefault(parentId, List.of()).stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : buildDownloadResponse(files.get(fileId), meta);
    }

    @Override
    public ResponseEntity<List<ParentLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        List<ParentLinkedFileDto> uploaded = new ArrayList<>();
        for (MultipartFile file : files) uploaded.add(uploadSingleAdditionalFile(parentId, file));
        return ResponseEntity.ok(uploaded);
    }

    @Override
    public ResponseEntity<List<ParentLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadSingleAdditionalFile(parentId, file)));
    }

    private ParentLinkedFileDto uploadSingleAdditionalFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            multiFileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            ParentLinkedFileDto dto = ParentLinkedFileDto.builder()
                    .id(fileId)
                    .originalFileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .mimetype(file.getContentType())
                    .version(1L)
                    .build();
            multiFileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);
            ParentDto parent = findById(parentId).getBody();
            if (parent != null) {
                if (parent.getAdditionalFiles() == null) parent.setAdditionalFiles(new ArrayList<>());
                parent.getAdditionalFiles().add(dto);
            }
            return dto;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload additional file", e);
        }
    }

    // ─── Single file ─────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        byte[] content = singleFileContent.get(id);
        ParentLinkedFileDto meta = singleFileMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build()
                : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<ParentDto> uploadFile(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            singleFileContent.put(id, file.getBytes());
            singleFileMetadata.put(id, ParentLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            ParentDto dto = parents.get(index);
            dto.setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public ResponseEntity<ParentDto> createWithFile(MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> created = create(dto);
        if (created.getStatusCode() == HttpStatus.CREATED && created.getBody() != null)
            uploadFile(created.getBody().getId(), file);
        return created;
    }

    @Override
    public ResponseEntity<ParentDto> updateWithFile(Long id, MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> updated = update(id, dto);
        if (updated.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return updated;
    }

    // ─── Image ───────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        byte[] content = imageContent.get(id);
        ParentLinkedFileDto meta = imageMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build()
                : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> created = create(dto);
        if (created.getStatusCode() == HttpStatus.CREATED && created.getBody() != null)
            uploadImage(created.getBody().getId(), file);
        return created;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, ParentDto dto) {
        ResponseEntity<ParentDto> updated = update(id, dto);
        if (updated.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return updated;
    }

    @Override
    public ResponseEntity<ParentDto> uploadImage(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            imageContent.put(id, file.getBytes());
            imageMetadata.put(id, ParentLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            ParentDto dto = parents.get(index);
            dto.setImagePath("/parents/" + id + "/image");
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────

    private boolean existsById(Long id) {
        return parents.stream().anyMatch(p -> p.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < parents.size(); i++) if (parents.get(i).getId().equals(id)) return i;
        return -1;
    }

    private ParentMinDto toMinDto(ParentDto full) {
        return ParentMinDto.builder()
                .id(full.getId()).code(full.getCode()).active(full.getActive())
                .firstName(full.getFirstName()).lastName(full.getLastName())
                .email(full.getEmail()).phone(full.getPhone())
                .imagePath(full.getImagePath()).originalFileName(full.getOriginalFileName())
                .build();
    }

    private ResponseEntity<Resource> buildDownloadResponse(byte[] content, ParentLinkedFileDto meta) {
        String filename = meta.getOriginalFileName() != null ? meta.getOriginalFileName() : "file";
        String mime = meta.getMimetype() != null ? meta.getMimetype() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(mime))
                .body(new ByteArrayResource(content));
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> buildPaginatedResponse(List<T> fullList, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        int total = fullList.size();
        int fromIndex = Math.min(pageNum * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<T> content = (fromIndex < toIndex) ? fullList.subList(fromIndex, toIndex) : Collections.emptyList();
        return ResponseEntity.ok(PaginatedResponseDto.<T>builder()
                .content(content).pageNumber(pageNum).pageSize(pageSize)
                .totalElements((long) total).totalPages((int) Math.ceil((double) total / pageSize))
                .build());
    }
}