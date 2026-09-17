package eu.isygoit.service.edyra;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.dto.data.ParentMinDto;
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
public class StudentMockService implements StudentFacadeServiceApi {

    private final List<StudentDto> students = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong fileIdGenerator = new AtomicLong(1L);

    private final Map<Long, Map<Long, byte[]>> multiFileStorage = new HashMap<>();
    private final Map<Long, List<StudentLinkedFileDto>> multiFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> singleFileContent = new HashMap<>();
    private final Map<Long, StudentLinkedFileDto> singleFileMetadata = new HashMap<>();
    private final Map<Long, byte[]> imageContent = new HashMap<>();
    private final Map<Long, StudentLinkedFileDto> imageMetadata = new HashMap<>();

    public StudentMockService() {
        initMockData();
    }

    private void initMockData() {
        long id = 1L;
        IEnumStudentStatus.Types[] statuses = {
                IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.ACTIVE,
                IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.ON_LEAVE, IEnumStudentStatus.Types.ACTIVE,
                IEnumStudentStatus.Types.PROBATIONARY, IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.ACTIVE,
                IEnumStudentStatus.Types.ACTIVE
        };

        String[] firstNames = {"Yasmine", "Omar", "Sarra", "Hedi", "Ines", "Mehdi", "Nour", "Rayan", "Lina", "Adam",
                "Maryam", "Ali", "Cyrine", "Youssef", "Kenza", "Ilyes", "Rim", "Aziz", "Chahd", "Bilel"};
        String[] lastNames  = {"Trabelsi", "Khelifi", "Mansouri", "Gharbi", "Ferchichi", "Ayari", "Bouazizi", "Chaabane",
                "Ben Amor", "Jebali", "Hamdi", "Zouari", "Mejri", "Saidi", "Kacem", "Bouhlel", "Tounsi", "Gharsallah",
                "Dridi", "Sassi"};
        String[] cities     = {"Tunis", "Sfax", "Sousse", "Ariana", "Nabeul", "Bizerte", "Gabès", "Monastir"};

        for (int i = 0; i < 20; i++) {
            long sid = id++;
            boolean male = (i % 2 == 0);
            students.add(student(
                    sid, "STU-000" + String.format("%02d", sid),
                    firstNames[i], lastNames[i],
                    male ? IEnumGender.Types.MALE : IEnumGender.Types.FEMALE,
                    cities[i % cities.length],
                    statuses[i % statuses.length]));
        }

        idGenerator.set(id);

        students.forEach(s -> {
            multiFileStorage.put(s.getId(), new HashMap<>());
            multiFileMetadata.put(s.getId(), new ArrayList<>());
        });
    }

    private StudentDto student(long id, String code, String firstName, String lastName,
                               IEnumGender.Types gender, String city, IEnumStudentStatus.Types status) {
        ParentMinDto father = ParentMinDto.builder()
                .id(id * 10 + 1).code("PRT-F-" + String.format("%05d", id)).active(true)
                .firstName("Mohamed").lastName(lastName).email("mohamed." + lastName.toLowerCase().replace(" ", "") + "@example.com")
                .phone("+216 98 111 " + String.format("%03d", 100 + id)).build();
        ParentMinDto mother = ParentMinDto.builder()
                .id(id * 10 + 2).code("PRT-M-" + String.format("%05d", id)).active(true)
                .firstName("Leila").lastName(lastName).email("leila." + lastName.toLowerCase().replace(" ", "") + "@example.com")
                .phone("+216 22 333 " + String.format("%03d", 100 + id)).build();

        StudentParentLinkDto link = StudentParentLinkDto.builder()
                .id(id * 100)
                .father(father).mother(mother)
                .situation(IEnumParentSituation.Types.MARRIED)
                .primaryContact(IEnumParentSelection.Types.MOTHER)
                .financialResponsible(IEnumParentSelection.Types.BOTH)
                .legalGuardian(IEnumParentSelection.Types.BOTH)
                .emergencyContact(IEnumParentSelection.Types.MOTHER)
                .notes(null)
                .build();

        return StudentDto.builder()
                .id(id).code(code).active(true).additionalFiles(new ArrayList<>())
                .firstName(firstName).lastName(lastName).gender(gender)
                .birthDate(LocalDate.of(2010 + (int) (id % 6), 1 + (int) (id % 12), 1 + (int) (id % 28)))
                .birthPlace(city + ", Tunisia")
                .nationalId(String.format("%08d", 1234500 + id))
                .nationality("Tunisia")
                .email(firstName.toLowerCase() + "." + lastName.toLowerCase().replace(" ", "") + "@student.greenwood-high.edu")
                .phone("+216 55 " + String.format("%03d", 100 + id) + " " + String.format("%03d", 400 + id))
                .address((10 + id) + " avenue Habib Bourguiba").city(city).postalCode("1001").country("Tunisia")
                .parents(Collections.singletonList(link))
                .studentCategory("REGULAR")
                .enrollmentDate(LocalDate.of(2024, 9, 2))
                .admissionNumber("ADM-2024-" + String.format("%04d", 7800 + id))
                .registrationNumber("REG-2024-" + String.format("%03d", 400 + id))
                .previousSchool("École primaire de " + city)
                .previousClass("Grade " + (6 + (id % 3)))
                .levels(new ArrayList<>()).classes(new ArrayList<>())
                .status(status)
                .languages(Arrays.asList(IEnumLanguage.Types.FR, IEnumLanguage.Types.AR))
                .hasSpecialNeeds(false).specialNeedsDescription(null)
                .hasScholarship(id % 5 == 0).scholarshipReference(id % 5 == 0 ? "Bourse nationale – 2024" : null)
                .bloodType(new String[]{"A+", "O+", "B+", "AB+", "O-"}[((int) id) % 5])
                .allergies(id % 7 == 0 ? "Arachides" : null)
                .medicalNotes(null).notes(null)
                .build();
    }

    // ─── CRUD ────────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<List<StudentMinDto>> findAllList() {
        return ResponseEntity.ok(students.stream().map(this::toMinDto).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<StudentDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(students));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentMinDto>> findAll(Integer page, Integer size) {
        return buildPaginatedResponse(students.stream().map(this::toMinDto).collect(Collectors.toList()), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentDto>> findAllFull(Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(students), page, size);
    }

    @Override
    public ResponseEntity<StudentDto> findById(Long id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst()
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) students.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentDto>> findAllFilteredByCriteria(String criteria, Integer page, Integer size) {
        return buildPaginatedResponse(new ArrayList<>(students), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> c = new HashMap<>();
        c.put("code", "String (exact match)");
        c.put("active", "Boolean (true/false)");
        c.put("firstName", "String (contains)");
        c.put("lastName", "String (contains)");
        c.put("status", "Enum IEnumStudentStatus");
        c.put("studentCategory", "String (exact match)");
        c.put("city", "String (contains)");
        return ResponseEntity.ok(c);
    }

    @Override
    public ResponseEntity<StudentDto> create(StudentDto object) {
        if (object.getId() != null && existsById(object.getId()))
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        object.setId(idGenerator.getAndIncrement());
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(new ArrayList<>());
        students.add(object);
        multiFileStorage.put(object.getId(), new HashMap<>());
        multiFileMetadata.put(object.getId(), new ArrayList<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(object);
    }

    @Override
    public ResponseEntity<List<StudentDto>> createBatch(List<StudentDto> objects) {
        List<StudentDto> created = new ArrayList<>();
        for (StudentDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                if (dto.getAdditionalFiles() == null) dto.setAdditionalFiles(new ArrayList<>());
                students.add(dto);
                multiFileStorage.put(dto.getId(), new HashMap<>());
                multiFileMetadata.put(dto.getId(), new ArrayList<>());
                created.add(dto);
            }
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<StudentDto> update(Long id, StudentDto object) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        object.setId(id);
        if (object.getAdditionalFiles() == null) object.setAdditionalFiles(multiFileMetadata.getOrDefault(id, new ArrayList<>()));
        else multiFileMetadata.put(id, object.getAdditionalFiles());
        if (object.getOriginalFileName() == null) object.setOriginalFileName(students.get(index).getOriginalFileName());
        if (object.getImagePath() == null) object.setImagePath(students.get(index).getImagePath());
        students.set(index, object);
        return ResponseEntity.ok(object);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        students.removeIf(s -> s.getId().equals(id));
        multiFileStorage.remove(id); multiFileMetadata.remove(id);
        singleFileContent.remove(id); singleFileMetadata.remove(id);
        imageContent.remove(id); imageMetadata.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids) if (existsById(id)) {
            students.removeIf(s -> s.getId().equals(id));
            multiFileStorage.remove(id); multiFileMetadata.remove(id);
            singleFileContent.remove(id); singleFileMetadata.remove(id);
            imageContent.remove(id); imageMetadata.remove(id); any = true;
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
        List<StudentLinkedFileDto> meta = multiFileMetadata.get(parentId);
        if (meta != null) meta.removeIf(f -> f.getId().equals(fileId));
        StudentDto parent = findById(parentId).getBody();
        if (parent != null && parent.getAdditionalFiles() != null)
            parent.getAdditionalFiles().removeIf(f -> f.getId().equals(fileId));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long parentId, Long fileId, Long version) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = multiFileStorage.get(parentId);
        if (files == null || !files.containsKey(fileId)) return ResponseEntity.notFound().build();
        StudentLinkedFileDto meta = multiFileMetadata.getOrDefault(parentId, List.of()).stream()
                .filter(f -> f.getId().equals(fileId)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(files.get(fileId), meta);
    }

    @Override
    public ResponseEntity<List<StudentLinkedFileDto>> uploadAdditionalFiles(Long parentId, MultipartFile[] files) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        List<StudentLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadSingleAdditionalFile(parentId, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<StudentLinkedFileDto>> uploadAdditionalFile(Long parentId, MultipartFile file) {
        if (!existsById(parentId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadSingleAdditionalFile(parentId, file)));
    }

    private StudentLinkedFileDto uploadSingleAdditionalFile(Long parentId, MultipartFile file) {
        try {
            Long fileId = fileIdGenerator.getAndIncrement();
            multiFileStorage.computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            StudentLinkedFileDto dto = StudentLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            multiFileMetadata.computeIfAbsent(parentId, k -> new ArrayList<>()).add(dto);
            StudentDto parent = findById(parentId).getBody();
            if (parent != null) {
                if (parent.getAdditionalFiles() == null) parent.setAdditionalFiles(new ArrayList<>());
                parent.getAdditionalFiles().add(dto);
            }
            return dto;
        } catch (IOException e) { throw new RuntimeException("Failed to upload additional file", e); }
    }

    // ─── Single file ─────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        byte[] content = singleFileContent.get(id);
        StudentLinkedFileDto meta = singleFileMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<StudentDto> uploadFile(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            singleFileContent.put(id, file.getBytes());
            singleFileMetadata.put(id, StudentLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            StudentDto dto = students.get(index);
            dto.setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(dto);
        } catch (IOException e) { throw new RuntimeException("Failed to upload file", e); }
    }

    @Override
    public ResponseEntity<StudentDto> createWithFile(MultipartFile file, StudentDto dto) {
        ResponseEntity<StudentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadFile(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<StudentDto> updateWithFile(Long id, MultipartFile file, StudentDto dto) {
        ResponseEntity<StudentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadFile(id, file);
        return u;
    }

    // ─── Image ───────────────────────────────────────────────────────────

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        if (!existsById(id)) return ResponseEntity.notFound().build();
        byte[] content = imageContent.get(id);
        StudentLinkedFileDto meta = imageMetadata.get(id);
        return content == null || meta == null ? ResponseEntity.notFound().build() : buildDownloadResponse(content, meta);
    }

    @Override
    public ResponseEntity<?> createWithImage(MultipartFile file, StudentDto dto) {
        ResponseEntity<StudentDto> c = create(dto);
        if (c.getStatusCode() == HttpStatus.CREATED && c.getBody() != null) uploadImage(c.getBody().getId(), file);
        return c;
    }

    @Override
    public ResponseEntity<?> updateWithImage(Long id, MultipartFile file, StudentDto dto) {
        ResponseEntity<StudentDto> u = update(id, dto);
        if (u.getStatusCode() == HttpStatus.OK) uploadImage(id, file);
        return u;
    }

    @Override
    public ResponseEntity<StudentDto> uploadImage(Long id, MultipartFile file) {
        int index = indexOf(id);
        if (index == -1) return ResponseEntity.notFound().build();
        try {
            imageContent.put(id, file.getBytes());
            imageMetadata.put(id, StudentLinkedFileDto.builder()
                    .id(id).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build());
            StudentDto dto = students.get(index);
            dto.setImagePath("/students/" + id + "/image");
            return ResponseEntity.ok(dto);
        } catch (IOException e) { throw new RuntimeException("Failed to upload image", e); }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────

    private boolean existsById(Long id) { return students.stream().anyMatch(s -> s.getId().equals(id)); }
    private int indexOf(Long id) { for (int i = 0; i < students.size(); i++) if (students.get(i).getId().equals(id)) return i; return -1; }

    private StudentMinDto toMinDto(StudentDto full) {
        return StudentMinDto.builder()
                .id(full.getId()).code(full.getCode()).active(full.getActive())
                .firstName(full.getFirstName()).lastName(full.getLastName())
                .email(full.getEmail()).phone(full.getPhone())
                .imagePath(full.getImagePath()).originalFileName(full.getOriginalFileName())
                .build();
    }

    private ResponseEntity<Resource> buildDownloadResponse(byte[] content, StudentLinkedFileDto meta) {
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