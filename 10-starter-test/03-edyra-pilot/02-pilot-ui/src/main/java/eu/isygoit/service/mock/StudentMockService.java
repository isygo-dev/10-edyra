package eu.isygoit.service.mock;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.util.CityCoordinates;
import lombok.RequiredArgsConstructor;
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
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class StudentMockService implements StudentFacadeServiceApi {

    private static final Pattern STUDENT_CODE_EXACT =
            Pattern.compile("^code = \"([^\"]+)\"$");
    private static final Pattern STUDENT_SINGLE_TERM =
            Pattern.compile("^\\(code ~ \"([^\"]+)\" \\| firstName ~ \"([^\"]+)\" \\| lastName ~ \"([^\"]+)\"\\)$");
    private static final Pattern STUDENT_FULL_NAME =
            Pattern.compile("^\\(firstName ~ \"([^\"]+)\" & lastName ~ \"([^\"]+)\"\\) \\| code ~ \"([^\"]+)\"$");

    private final MockStore store;

    private static boolean contains(String value, String query) {
        return value != null && query != null
                && value.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    @Override
    public ResponseEntity<List<StudentMinDto>> findAllList() {
        return ResponseEntity.ok(store.getStudents().stream().map(this::toMin).toList());
    }

    @Override
    public ResponseEntity<List<StudentDto>> findAllListFull() {
        return ResponseEntity.ok(new ArrayList<>(store.getStudents()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentMinDto>> findAll(Integer p, Integer s) {
        return paginate(store.getStudents().stream().map(this::toMin).toList(), p, s);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentDto>> findAllFull(Integer p, Integer s) {
        return paginate(new ArrayList<>(store.getStudents()), p, s);
    }

    @Override
    public ResponseEntity<StudentDto> findById(Long id) {
        return store.findStudent(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) store.getStudents().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentDto>> findAllFilteredByCriteria(String c, Integer p, Integer s) {
        List<StudentDto> students = new ArrayList<>(store.getStudents());
        Matcher exactCode = STUDENT_CODE_EXACT.matcher(c == null ? "" : c.trim());
        Matcher singleTerm = STUDENT_SINGLE_TERM.matcher(c == null ? "" : c.trim());
        Matcher fullName = STUDENT_FULL_NAME.matcher(c == null ? "" : c.trim());
        if (exactCode.matches()) {
            String code = exactCode.group(1);
            students.removeIf(student -> !code.equalsIgnoreCase(student.getCode()));
        } else if (singleTerm.matches()) {
            String codeTerm = singleTerm.group(1);
            String firstNameTerm = singleTerm.group(2);
            String lastNameTerm = singleTerm.group(3);
            students.removeIf(student -> !contains(student.getCode(), codeTerm)
                    && !contains(student.getFirstName(), firstNameTerm)
                    && !contains(student.getLastName(), lastNameTerm));
        } else if (fullName.matches()) {
            String firstNameTerm = fullName.group(1);
            String lastNameTerm = fullName.group(2);
            String codeTerm = fullName.group(3);
            students.removeIf(student -> !(contains(student.getFirstName(), firstNameTerm)
                    && contains(student.getLastName(), lastNameTerm))
                    && !contains(student.getCode(), codeTerm));
        }
        return paginate(students, p, s);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return ResponseEntity.ok(List.of(
                new CriteriaFieldDto("code", "String (exact)"),
                new CriteriaFieldDto("status", "Enum IEnumStudentStatus"),
                new CriteriaFieldDto("city", "String (contains)")));
    }

    // ===== status workflow (rules shared with the real service through IEnumStudentStatus) =====
    @Override
    public List<eu.isygoit.dto.data.StatusTransitionOptionDto> transitions(Long id) {
        StudentDto student = store.findStudent(id).orElseThrow(() -> new NoSuchElementException("student " + id));
        return eu.isygoit.enums.IEnumStudentStatus.nextStatuses(student.getStatus()).stream()
                .map(target -> eu.isygoit.dto.data.StatusTransitionOptionDto.builder().status(target.name())
                        .reasonRequired(eu.isygoit.enums.IEnumStudentStatus.requiresReason(target)).build())
                .toList();
    }

    @Override
    public StudentDto transition(Long id, eu.isygoit.dto.data.StatusTransitionRequestDto request) {
        StudentDto student = store.findStudent(id).orElseThrow(() -> new NoSuchElementException("student " + id));
        eu.isygoit.enums.IEnumStudentStatus.Types target =
                eu.isygoit.enums.IEnumStudentStatus.Types.valueOf(request.getToStatus());
        if (!eu.isygoit.enums.IEnumStudentStatus.canTransition(student.getStatus(), target)) {
            throw new IllegalArgumentException("Status change not allowed: " + student.getStatus() + " -> " + target);
        }
        student.setStatus(target);
        return student;
    }

    @Override
    public List<eu.isygoit.dto.data.EnrollmentDto> enrollments(Long id) {
        String code = store.findStudent(id).map(StudentDto::getCode).orElse(null);
        return store.getEnrollments().stream()
                .filter(e -> code != null && code.equals(e.getStudent()))
                .sorted(java.util.Comparator.comparing(eu.isygoit.dto.data.EnrollmentDto::getRegistrationDate,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<eu.isygoit.dto.data.StatusChangeDto> history(Long id) {
        return List.of();
    }

    /**
     * The mock store keeps no class membership, so the lookup has nothing to offer.
     */
    @Override
    public List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(List<String> classes) {
        return List.of();
    }

    @Override
    public ResponseEntity<List<AddressMapDto>> getStudentLocations() {
        return ResponseEntity.ok(store.getStudents().stream()
                .filter(student -> student.getCity() != null && !student.getCity().isBlank())
                .map(student -> {
                    CityCoordinates.Position position = CityCoordinates.find(student.getCity()).orElse(null);
                    return AddressMapDto.builder()
                            .id(student.getId())
                            .code(student.getCode())
                            .firstName(student.getFirstName())
                            .lastName(student.getLastName())
                            .address(student.getAddress())
                            .city(student.getCity().trim())
                            .postalCode(student.getPostalCode())
                            .country(student.getCountry())
                            .status(student.getStatus())
                            .latitude(position == null ? null : position.latitude())
                            .longitude(position == null ? null : position.longitude())
                            .build();
                })
                .toList());
    }

    @Override
    public ResponseEntity<StudentDto> create(StudentDto o) {
        if (o.getId() != null && store.findStudent(o.getId()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        o.setId(store.getStudentIdGen().getAndIncrement());
        // server-owned values, never taken from the client
        o.setCode(String.format("STU%06d", o.getId()));
        o.setAdmissionNumber("ADM-" + o.getCode());
        o.setRegistrationNumber(null);
        o.setEnrollmentDate(null);
        if (o.getAdditionalFiles() == null) o.setAdditionalFiles(new ArrayList<>());
        store.getStudents().add(o);
        store.getStudentFiles().put(o.getId(), new HashMap<>());
        return ResponseEntity.status(HttpStatus.CREATED).body(o);
    }

    @Override
    public ResponseEntity<List<StudentDto>> createBatch(List<StudentDto> objects) {
        if (objects == null || objects.isEmpty()) return ResponseEntity.badRequest().build();
        List<StudentDto> created = new ArrayList<>();
        for (StudentDto dto : objects) {
            ResponseEntity<StudentDto> r = create(dto);
            if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) created.add(r.getBody());
        }
        return created.isEmpty() ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<StudentDto> update(Long id, StudentDto o) {
        Optional<StudentDto> opt = store.findStudent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        o.setId(id);
        // permanent or derived: the stored values win over anything the client sends
        o.setCode(opt.get().getCode());
        o.setAdmissionNumber(opt.get().getAdmissionNumber());
        o.setRegistrationNumber(opt.get().getRegistrationNumber());
        o.setEnrollmentDate(opt.get().getEnrollmentDate());
        store.getStudents().set(store.getStudents().indexOf(opt.get()), o);
        return ResponseEntity.ok(o);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (store.findStudent(id).isEmpty()) return ResponseEntity.notFound().build();
        store.getStudents().removeIf(s -> s.getId().equals(id));
        store.getStudentFiles().remove(id);
        store.getStudentSingleFile().remove(id);
        store.getStudentImage().remove(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().build();
        boolean any = false;
        for (Long id : ids)
            if (store.findStudent(id).isPresent()) {
                delete(id);
                any = true;
            }
        return any ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Boolean> updateAdditionalFileCategory(Long p, Long f, String category) {
        Optional<StudentDto> opt = store.findStudent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().stream().filter(x -> f.equals(x.getId())).forEach(x -> x.setFileCategory(category));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteAdditionalFile(Long p, Long f) {
        Optional<StudentDto> opt = store.findStudent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getStudentFiles().get(p);
        if (files == null || files.remove(f) == null) return ResponseEntity.notFound().build();
        opt.get().getAdditionalFiles().removeIf(x -> x.getId().equals(f));
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Resource> download(Long p, Long f, Long v) {
        Optional<StudentDto> opt = store.findStudent(p);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Map<Long, byte[]> files = store.getStudentFiles().get(p);
        if (files == null || !files.containsKey(f)) return ResponseEntity.notFound().build();
        StudentLinkedFileDto meta = opt.get().getAdditionalFiles().stream()
                .filter(x -> x.getId().equals(f)).findFirst().orElse(null);
        return meta == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + meta.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(meta.getMimetype()))
                .body(new ByteArrayResource(files.get(f)));
    }

    @Override
    public ResponseEntity<List<StudentLinkedFileDto>> uploadAdditionalFiles(Long p, MultipartFile[] files) {
        if (store.findStudent(p).isEmpty()) return ResponseEntity.notFound().build();
        List<StudentLinkedFileDto> out = new ArrayList<>();
        for (MultipartFile f : files) out.add(uploadOne(p, f));
        return ResponseEntity.ok(out);
    }

    @Override
    public ResponseEntity<List<StudentLinkedFileDto>> uploadAdditionalFile(Long p, MultipartFile file) {
        if (store.findStudent(p).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Collections.singletonList(uploadOne(p, file)));
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long id, Long version) {
        byte[] c = store.getStudentSingleFile().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
    }

    @Override
    public ResponseEntity<StudentDto> uploadFile(Long id, MultipartFile file) {
        Optional<StudentDto> opt = store.findStudent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getStudentSingleFile().put(id, file.getBytes());
            opt.get().setOriginalFileName(file.getOriginalFilename());
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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

    @Override
    public ResponseEntity<Resource> downloadImage(Long id) throws IOException {
        byte[] c = store.getStudentImage().get(id);
        return c == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(c));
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
        Optional<StudentDto> opt = store.findStudent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        try {
            store.getStudentImage().put(id, file.getBytes());
            opt.get().setImagePath("/students/" + id + "/image");
            return ResponseEntity.ok(opt.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private StudentLinkedFileDto uploadOne(Long parentId, MultipartFile file) {
        try {
            Long fileId = store.getFileIdGen().getAndIncrement();
            store.getStudentFiles().computeIfAbsent(parentId, k -> new HashMap<>()).put(fileId, file.getBytes());
            StudentLinkedFileDto dto = StudentLinkedFileDto.builder()
                    .id(fileId).originalFileName(file.getOriginalFilename())
                    .size(file.getSize()).mimetype(file.getContentType()).version(1L).build();
            store.findStudent(parentId).ifPresent(s -> s.getAdditionalFiles().add(dto));
            return dto;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private StudentMinDto toMin(StudentDto s) {
        return StudentMinDto.builder()
                .id(s.getId())
                .code(s.getCode())
                .status(s.getStatus())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .phone(s.getPhone())
                .imagePath(s.getImagePath())
                .originalFileName(s.getOriginalFileName())
                .admissionNumber(s.getAdmissionNumber())
                .registrationNumber(s.getRegistrationNumber())
                .enrollmentDate(s.getEnrollmentDate())
                .gender(s.getGender())
                .title(s.getTitle())
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> paginate(List<T> full, Integer page, Integer size) {
        int p = page != null ? page : 0, s = size != null ? size : 20;
        int total = full.size();
        int from = Math.min(p * s, total), to = Math.min(from + s, total);
        List<T> content = from < to ? full.subList(from, to) : Collections.emptyList();
        return ResponseEntity.ok(PaginatedResponseDto.<T>builder()
                .content(content).pageNumber(p).pageSize(s)
                .totalElements((long) total).totalPages((int) Math.ceil((double) total / s)).build());
    }

    @Override
    public ResponseEntity<Boolean> updateFileCategory(Long parentId, String category) {
        Optional<StudentDto> opt = store.findStudent(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setFileCategory(category);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteFile(Long parentId) {
        Optional<StudentDto> opt = store.findStudent(parentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        opt.get().setOriginalFileName(null);
        return ResponseEntity.ok(true);
    }

    @Override
    public ResponseEntity<Boolean> deleteImage(Long id) {
        Optional<StudentDto> opt = store.findStudent(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        store.getStudentImage().remove(id);
        opt.get().setImagePath(null);
        return ResponseEntity.ok(true);
    }
}