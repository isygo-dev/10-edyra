package eu.isygoit.service.edyra;

import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.*;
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
public class StaffMockService implements StaffFacadeServiceApi {

    private final List<StaffDto> staffList = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    private final Map<Long, Map<Long, byte[]>> multiFileStorage = new HashMap<>();
    private final Map<Long, List<StaffLinkedFileDto>> multiFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> singleFileContent = new HashMap<>();
    private final Map<Long, StaffLinkedFileDto> singleFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> imageContent = new HashMap<>();
    private final Map<Long, StaffLinkedFileDto> imageMetadata = new HashMap<>();

    public StaffMockService() {
        initMockData();
    }

    private void initMockData() {
        long id = 1L;

        staffList.add(staff(id++, "STF-00001", "Amina", "Ben Salah", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.MANAGEMENT, IEnumStaffStatus.Types.ACTIVE, "MANAGEMENT", "Principal", "A1", "Direction", "Mathématiques"));
        staffList.add(staff(id++, "STF-00002", "Hatem", "Khelifi", IEnumGender.Types.MALE, IEnumStaffRole.Types.MANAGEMENT, IEnumStaffStatus.Types.ACTIVE, "MANAGEMENT", "Vice-Principal", "A2", "Direction", "Physique"));
        staffList.add(staff(id++, "STF-00003", "Yassine", "Trabelsi", IEnumGender.Types.MALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "Mathematics Teacher", "P1", "Sciences", "Mathématiques"));
        staffList.add(staff(id++, "STF-00004", "Sonia", "Mansouri", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "French Teacher", "P1", "Lettres", "Français"));
        staffList.add(staff(id++, "STF-00005", "Nabil", "Gharbi", IEnumGender.Types.MALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "Physics Teacher", "P2", "Sciences", "Physique"));
        staffList.add(staff(id++, "STF-00006", "Rym", "Ferchichi", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ON_LEAVE, "TEACHING", "English Teacher", "P2", "Lettres", "Anglais"));
        staffList.add(staff(id++, "STF-00007", "Hichem", "Ayari", IEnumGender.Types.MALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "History Teacher", "P2", "Sciences Humaines", "Histoire"));
        staffList.add(staff(id++, "STF-00008", "Ines", "Bouazizi", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "Biology Teacher", "P2", "Sciences", "SVT"));
        staffList.add(staff(id++, "STF-00009", "Moez", "Chaabane", IEnumGender.Types.MALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "Computer Science Teacher", "P2", "Sciences", "Informatique"));
        staffList.add(staff(id++, "STF-00010", "Hela", "Jebali", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.TEACHER, IEnumStaffStatus.Types.ACTIVE, "TEACHING", "Arabic Teacher", "P1", "Lettres", "Arabe"));
        staffList.add(staff(id++, "STF-00011", "Slim", "Hamdi", IEnumGender.Types.MALE, IEnumStaffRole.Types.ADMINISTRATIVE, IEnumStaffStatus.Types.ACTIVE, "ADMINISTRATIVE", "Registrar", "B1", "Scolarité", null));
        staffList.add(staff(id++, "STF-00012", "Amel", "Zouari", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.ADMINISTRATIVE, IEnumStaffStatus.Types.ACTIVE, "ADMINISTRATIVE", "Accountant", "B1", "Finances", null));
        staffList.add(staff(id++, "STF-00013", "Ridha", "Mejri", (IEnumGender.Types.MALE), (IEnumStaffRole.Types.ADMINISTRATIVE), (IEnumStaffStatus.Types.ACTIVE),"ADMINISTRATIVE","HR Officer","B2","RH",             null));
        staffList.add(staff(id++, "STF-00014", "Nadia", "Ben Amor", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.ADMINISTRATIVE, IEnumStaffStatus.Types.ACTIVE, "ADMINISTRATIVE", "Secretary", "B1", "Direction", null));
        staffList.add(staff(id++, "STF-00015", "Anis", "Saidi", IEnumGender.Types.MALE, IEnumStaffRole.Types.TECHNICAL, IEnumStaffStatus.Types.ACTIVE, "TECHNICAL", "IT Support", "C1", "DSI", null));
        staffList.add(staff(id++, "STF-00016", "Walid", "Kacem", IEnumGender.Types.MALE, IEnumStaffRole.Types.TECHNICAL, IEnumStaffStatus.Types.ACTIVE, "TECHNICAL", "Lab Technician", "C1", "Sciences", null));
        staffList.add(staff(id++, "STF-00017", "Fatma", "Bouhlel", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.HEALTH, IEnumStaffStatus.Types.ACTIVE, "HEALTH", "School Nurse", "C2", "Infirmerie", null));
        staffList.add(staff(id++, "STF-00018", "Salma", "Tounsi", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.COUNSELLING, IEnumStaffStatus.Types.ACTIVE, "COUNSELLING", "Career Counsellor", "B2", "Orientation", null));
        staffList.add(staff(id++, "STF-00019", "Mounir", "Gharsallah", IEnumGender.Types.MALE, IEnumStaffRole.Types.SERVICE, IEnumStaffStatus.Types.ACTIVE, "SERVICE", "Security Guard", "D1", "Sécurité", null));
        staffList.add(staff(id++, "STF-00020", "Wafa", "Dridi", IEnumGender.Types.FEMALE, IEnumStaffRole.Types.LIBRARY, IEnumStaffStatus.Types.ACTIVE, "LIBRARY", "Librarian", "C2", "Bibliothèque", null));

        idGenerator.set(id);

        staffList.forEach(s -> {
            multiFileStorage.put(s.getId(), new HashMap<>());
            multiFileMetadata.put(s.getId(), new ArrayList<>());
        });
    }

    private StaffDto staff(long id, String code, String firstName, String lastName,
                           IEnumGender.Types gender, IEnumStaffRole.Types role, IEnumStaffStatus.Types status,
                           String category, String jobTitle, String grade, String service, String mainSubject) {
        return StaffDto.builder()
                .id(id).code(code).active(true).additionalFiles(new ArrayList<>())
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(LocalDate.of(1975 + (int) (id % 25), 1 + (int) (id % 12), 1 + (int) (id % 28)))
                .nationalId(String.format("%08d", 8912340 + id))
                .email(firstName.toLowerCase() + "." + lastName.toLowerCase().replace(" ", "") + "@greenwood-high.edu")
                .phone("+216 22 " + String.format("%03d", 100 + id) + " " + String.format("%03d", 500 + id))
                .address((10 + id) + " rue des Oliviers").city("Tunis").postalCode("1002").country("Tunisia")
                .emergencyContactName("Karim " + lastName).emergencyContactPhone("+216 98 " + String.format("%03d", 200 + id) + " " + String.format("%03d", 300 + id))
                .role(role).status(status).staffCategory(category).jobTitle(jobTitle).grade(grade)
                .service(service).site("Main Campus").department(service)
                .hireDate(LocalDate.of(2015 + (int) (id % 9), 9, 1))
                .contractStartDate(LocalDate.of(2024, 9, 1))
                .contractEndDate(role == IEnumStaffRole.Types.TEACHER ? LocalDate.of(2025, 8, 31) : null)
                .probationEndDate(LocalDate.of(2024, 12, 1))
                .contractType(role == IEnumStaffRole.Types.TEACHER ? IEnumContractType.Types.FIXED_TERM : IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.FULL_TIME).weeklyHours(18.0).fte(1.0)
                .workSchedule("Mon-Fri 08:00-16:00").remainingLeaveDays(12 + (int) (id % 10))
                .languages(Arrays.asList(IEnumLanguage.Types.FR, IEnumLanguage.Types.EN, IEnumLanguage.Types.AR))
                .certifications(new ArrayList<>()).skills(new ArrayList<>()).trainings(new ArrayList<>())
                .qualifications("Master's degree + CAPES")
                .notes(null)
                .build();
    }

    // ─── CRUD ────────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<List<StaffMinDto>> findAllList() {
        return ResponseEntity.ok(staffList.stream().map(this::toMinDto).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<StaffDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(staffList));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffMinDto>> findAll(Integer page, Integer size) {
        return buildPaginatedResponse(staffList.stream().map(this::toMinDto).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(staffList), page, size);
    }

    @Override
    public ResponseEntity<StaffDto> findById(Long id) {
        return staffList.stream().filter(s -> s.getId().equals(id)).findFirst()
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) staffList.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StaffDto>> findAllFilteredByCriteria(String criteria, Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(staffList), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> c = new HashMap<>();
        c.put("code", "String (exact match)");
        c.put("active", "Boolean (true/false)");
        c.put("firstName", "String (contains)");
        c.put("lastName", "String (contains)");
        c.put("role", "Enum IEnumStaffRole");
        c.put("status", "Enum IEnumStaffStatus");
        c.put("staffCategory", "String (exact match)");
        c.put("department", "String (contains)");
        return ResponseEntity.ok(c);
    }

    @Override
    public ResponseEntity<StaffDto> create(StaffDto object) {
        if (object.getId() != null && existsById(object.getId()))
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        object.setId(idGenerator.getAndIncrement());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());
        staffList.add(object);
        multiFileStorage.put(object.getId(), new HashMap<>());
        multiFileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<StaffDto>> createBatch(List<StaffDto> objects) {
        List<StaffDto> created = new ArrayList<>();
        for (StaffDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                if (dto.getAdditionalFiles() == null) dto.setAdditionalFiles(new ArrayList<>());
                staffList.add(dto);
                multiFileStorage.put(dto.getId(), new HashMap<>());
                multiFileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            }
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<StaffDto> update(Long id, StaffDto object) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        object.setId(id);
        if (object.getAdditionalFiles() == null)
            object.setAdditionalFiles(multiFileMetadata.getOrDefault(id, new ArrayList<>()));
        else multiFileMetadata.put(id, object.getAdditionalFiles());
        if (object.getOriginalFileName() == null)
            object.setOriginalFileName(staffList.get(index).getOriginalFileName());
        if (object.getImagePath() == null) object.setImagePath(staffList.get(index).getImagePath());
        staffList.set(index, object);
        return ResponseEntity.ok(object);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        staffList.removeIf(s -> s.getId().equals(id));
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
        boolean any = false;
        for (Long id : ids)
            if (existsById(id)) {
                staffList.removeIf(s -> s.getId().equals(id));
                multiFileStorage.remove(id);
                multiFileMetadata.remove(id);
                singleFileContent.remove(id);
                singleFileMetadata.remove(id);
                imageContent.remove(id);
                imageMetadata.remove(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ─── Multi-file ──────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long parentId, Long fileId) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        files.remove(fileId);
        List<StaffLinkedFileDto> meta = multiFileMetadata.get(parentId);
        if (meta != null) meta.removeIf(f -> f.getId().equals(fileId));
        StaffDto parent = findById(parentId).getBody();
        if (parent != null && parent.getAdditionalFiles() != null)
            parent.getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        StaffLinkedFileDto meta = multiFileMetadata.getOrDefault(parentId, List.of()).stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(files.get(fileId), meta);
    }

    @Override
    public ResponseEntity<List<StaffLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        List<StaffLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadSingleAdditionalFile(parentId, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<StaffLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadSingleAdditionalFile(parentId, file)));
    }

    private StaffLinkedFileDto uploadSingleAdditionalFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            multiFileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            StaffLinkedFileDto dto = StaffLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            multiFileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);
            StaffDto parent = findById(parentId).getBody();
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
        StaffLinkedFileDto meta = singleFileMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<StaffDto> uploadFile(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            singleFileContent.put(id, file.getBytes());
            singleFileMetadata.put(id, StaffLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            StaffDto dto = staffList.get(index);
            dto.setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public ResponseEntity<StaffDto> createWithFile(MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<StaffDto> updateWithFile(Long id, MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    // ─── Image ───────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        byte[] content = imageContent.get(id);
        StaffLinkedFileDto meta = imageMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, StaffDto dto) {
        ResponseEntity<StaffDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<StaffDto> uploadImage(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            imageContent.put(id, file.getBytes());
            imageMetadata.put(id, StaffLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            StaffDto dto = staffList.get(index);
            dto.setImagePath("/staff/" + id + "/image");
            return ResponseEntity.ok(dto);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────

    private boolean existsById(Long id) {
        return staffList.stream().anyMatch(s -> s.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < staffList.size(); i++) if (staffList.get(i).getId().equals(id)) return i;
        return -1;
    }

    private StaffMinDto toMinDto(StaffDto full) {
        return StaffMinDto.builder()
                .id(full.getId()).code(full.getCode()).active(full.getActive())
                .firstName(full.getFirstName()).lastName(full.getLastName())
                .email(full.getEmail()).phone(full.getPhone())
                .imagePath(full.getImagePath()).originalFileName(full.getOriginalFileName())
                .build();
    }

    private ResponseEntity<Resource> buildDownloadResponse(byte[] content, StaffLinkedFileDto meta) {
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