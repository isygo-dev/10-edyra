package eu.isygoit.mapper;

import eu.isygoit.dto.data.TeachingGroupDto;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Student;
import eu.isygoit.model.TeachingGroup;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Mapper(
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        componentModel = "spring")
public interface TeachingGroupMapper extends EntityMapper<TeachingGroup, TeachingGroupDto> {

    @Override
    @Transactional(readOnly = true)
    TeachingGroupDto entityToDto(TeachingGroup teachingGroup);

    @Override
    @Transactional(readOnly = true)
    List<TeachingGroupDto> listEntityToDto(List<TeachingGroup> teachingGroups);

    default Set<SchoolClass> mapSchoolClasses(List<String> codes) {
        return codes == null ? null : codes.stream()
                .map(code -> SchoolClass.builder().code(code).build())
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    default List<String> mapSchoolClasses(Set<SchoolClass> schoolClasses) {
        return schoolClasses == null ? null : schoolClasses.stream()
                .map(SchoolClass::getCode)
                .sorted(Comparator.nullsLast(String::compareTo))
                .toList();
    }

    default Set<Student> mapStudents(List<String> codes) {
        return codes == null ? null : codes.stream()
                .map(code -> Student.builder().code(code).build())
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    default List<String> mapStudents(Set<Student> students) {
        return students == null ? null : students.stream()
                .map(Student::getCode)
                .sorted(Comparator.nullsLast(String::compareTo))
                .toList();
    }
}
