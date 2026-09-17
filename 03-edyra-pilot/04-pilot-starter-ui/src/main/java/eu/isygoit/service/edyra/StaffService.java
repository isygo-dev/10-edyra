package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumWorkload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Service layer for managing staff members.
 * Provides CRUD operations, search, and filtering capabilities.
 */
@Slf4j
@Service
public class StaffService {

    /**
     * In-memory list of staff members.
     */
    private final List<StaffDto> staffs = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public StaffService() {
        initMockData();
    }

    /**
     * Initializes the in-memory data with realistic mock staff members.
     * This method is used for demonstration and testing purposes.
     */
    private void initMockData() {
        // Teachers
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-001")
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@ecole.fr")
                .phone("0612345678")
                .role(IEnumStaffRole.Types.TEACHER)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2010, 9, 1))
                .department("Mathematics")
                .qualifications("CAPES Maths, Master Mathematics")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.FULL_TIME)
                .remainingLeaveDays(15)
                .trainings(List.of("Digital Teaching", "Active Pedagogy"))
                .notes("Head teacher")
                .build());

        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-002")
                .firstName("Marie")
                .lastName("Martin")
                .email("marie.martin@ecole.fr")
                .phone("0623456789")
                .role(IEnumStaffRole.Types.TEACHER)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2015, 9, 1))
                .department("French Literature")
                .qualifications("CAPES Letters, Master Literature")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.HOURLY)
                .remainingLeaveDays(12)
                .trainings(List.of("Critical Reading", "Creative Writing"))
                .notes("Head of library")
                .build());

        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-003")
                .firstName("Pierre")
                .lastName("Bernard")
                .email("pierre.bernard@ecole.fr")
                .phone("0634567890")
                .role(IEnumStaffRole.Types.TEACHER)
                .status(IEnumStaffStatus.Types.ON_LEAVE)
                .hireDate(LocalDate.of(2018, 9, 1))
                .department("SVT")
                .qualifications("CAPES SVT, Master Biology")
                .contractType(IEnumContractType.Types.CIVIL_SERVANT)
                .workload(IEnumWorkload.Types.QUARTER_TIME)
                .remainingLeaveDays(8)
                .trainings(List.of("Experimental SVT", "Ecology"))
                .notes("On leave until 15/09/2025")
                .build());

        // Administrative
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-004")
                .firstName("Sophie")
                .lastName("Dubois")
                .email("sophie.dubois@ecole.fr")
                .phone("0645678901")
                .role(IEnumStaffRole.Types.ADMINISTRATIVE)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2012, 10, 15))
                .department("Administration")
                .qualifications("BTS Management, HR License")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.FULL_TIME)
                .remainingLeaveDays(18)
                .trainings(List.of("HR Management", "GDPR"))
                .notes("Head of secretariat")
                .build());

        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-005")
                .firstName("Nicolas")
                .lastName("Lefèvre")
                .email("nicolas.lefevre@ecole.fr")
                .phone("0656789012")
                .role(IEnumStaffRole.Types.ADMINISTRATIVE)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2020, 3, 1))
                .department("Accounting")
                .qualifications("BTS Accounting")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.QUARTER_TIME)
                .remainingLeaveDays(14)
                .trainings(List.of("SAGE Software", "Advanced Excel"))
                .notes("Accounting manager")
                .build());

        // Management
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-006")
                .firstName("Isabelle")
                .lastName("Durand")
                .email("isabelle.durand@ecole.fr")
                .phone("0667890123")
                .role(IEnumStaffRole.Types.MANAGEMENT)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2005, 8, 25))
                .department("Management")
                .qualifications("Head of School, Master Management")
                .contractType(IEnumContractType.Types.CIVIL_SERVANT)
                .workload(IEnumWorkload.Types.FULL_TIME)
                .remainingLeaveDays(22)
                .trainings(List.of("Management", "Crisis Management"))
                .notes("Principal")
                .build());

        // Technical
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-007")
                .firstName("Thomas")
                .lastName("Moreau")
                .email("thomas.moreau@ecole.fr")
                .phone("0678901234")
                .role(IEnumStaffRole.Types.TECHNICAL)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2016, 6, 1))
                .department("Maintenance")
                .qualifications("CAP Maintenance, BTS Electrotechnics")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.HALF_TIME)
                .remainingLeaveDays(10)
                .trainings(List.of("Electrical Safety", "Building Management"))
                .notes("Head of technical services")
                .build());

        // Service (Catering)
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-008")
                .firstName("Catherine")
                .lastName("Moulin")
                .email("catherine.moulin@ecole.fr")
                .phone("0689012345")
                .role(IEnumStaffRole.Types.SERVICE)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2019, 9, 1))
                .department("Catering")
                .qualifications("CAP Cuisine, HACCP")
                .contractType(IEnumContractType.Types.PERMANENT)
                .workload(IEnumWorkload.Types.HALF_TIME)
                .remainingLeaveDays(12)
                .trainings(List.of("HACCP", "Stock Management"))
                .notes("Head chef")
                .build());

        // Other (Communication)
        staffs.add(StaffDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("EMP-009")
                .firstName("Julie")
                .lastName("Petit")
                .email("julie.petit@ecole.fr")
                .phone("0690123456")
                .role(IEnumStaffRole.Types.OTHER)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .hireDate(LocalDate.of(2024, 1, 15))
                .department("Communication")
                .qualifications("Master Communication")
                .contractType(IEnumContractType.Types.FIXED_TERM)
                .workload(IEnumWorkload.Types.HALF_TIME)
                .remainingLeaveDays(5)
                .trainings(List.of("Digital Marketing", "Social Media"))
                .notes("Communication officer")
                .build());

        idGenerator.set(10L);
    }

    /**
     * Retrieves all staff members.
     *
     * @return list of all staff members
     */
    public List<StaffDto> findAll() {
        return new ArrayList<>(staffs);
    }

    /**
     * Finds a staff member by ID.
     *
     * @param id the staff ID
     * @return Optional containing the staff member, or empty if not found
     */
    public Optional<StaffDto> findById(Long id) {
        return staffs.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    /**
     * Saves a staff member (create if ID is null, otherwise update).
     *
     * @param dto the staff data to save
     * @return the saved staff member with generated ID and code
     */
    public StaffDto save(StaffDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumStaffStatus.Types.ACTIVE);
            if (dto.getCode() == null || dto.getCode().isBlank()) {
                dto.setCode(generateCode());
            }
            staffs.add(dto);
        } else {
            Optional<StaffDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = staffs.indexOf(existing.get());
                staffs.set(index, dto);
            } else {
                throw new RuntimeException("Staff member not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    /**
     * Deletes a staff member by ID.
     *
     * @param id the staff ID to delete
     */
    public void deleteById(Long id) {
        staffs.removeIf(s -> s.getId().equals(id));
    }

    /**
     * Filters staff members by role.
     *
     * @param role the role to filter by
     * @return list of staff members with the specified role
     */
    public List<StaffDto> findByRole(IEnumStaffRole.Types role) {
        return staffs.stream()
                .filter(s -> s.getRole() == role)
                .collect(Collectors.toList());
    }

    /**
     * Filters staff members by department.
     *
     * @param department the department name
     * @return list of staff members in the specified department
     */
    public List<StaffDto> findByDepartment(String department) {
        return staffs.stream()
                .filter(s -> s.getDepartment().equals(department))
                .collect(Collectors.toList());
    }

    /**
     * Searches staff members by name, email, department, or qualifications.
     *
     * @param query the search string
     * @return list of matching staff members
     */
    public List<StaffDto> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        String lower = query.toLowerCase();
        return staffs.stream()
                .filter(s -> s.getFirstName().toLowerCase().contains(lower) ||
                        s.getLastName().toLowerCase().contains(lower) ||
                        s.getEmail().toLowerCase().contains(lower) ||
                        s.getDepartment().toLowerCase().contains(lower) ||
                        (s.getQualifications() != null && s.getQualifications().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
    }

    /**
     * Filters staff members by status.
     *
     * @param status the status to filter by
     * @return list of staff members with the specified status
     */
    public List<StaffDto> findByStatus(IEnumStaffStatus.Types status) {
        return staffs.stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Generates a unique employee code based on the current number of staff.
     *
     * @return a new employee code
     */
    private String generateCode() {
        long count = staffs.size() + 1;
        return "EMP-" + String.format("%03d", count);
    }
}