package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The reference lists the admission screens link to (staff in charge, school levels, groups), loaded once per
 * screen and used to turn the stored codes / ids into display names. A list that cannot be loaded stays empty:
 * the raw code is then shown instead of a name.
 */
@Slf4j
public final class AdmissionLookups {

    private final List<StaffMinDto> staff;
    private final List<SchoolLevelMinDto> levels;
    private volatile List<AdmissionProspectGroupMinDto> groups;

    private AdmissionLookups(List<StaffMinDto> staff, List<SchoolLevelMinDto> levels,
                             List<AdmissionProspectGroupMinDto> groups) {
        this.staff = staff;
        this.levels = levels;
        this.groups = groups;
    }

    public static AdmissionLookups load(StaffServiceApi staffService, SchoolLevelServiceApi levelService,
                                        AdmissionProspectGroupServiceApi groupService) {
        return new AdmissionLookups(
                AdmissionLookups.<StaffMinDto>fetch("staff", staffService == null ? null : () -> staffService.findAllList().getBody()),
                AdmissionLookups.<SchoolLevelMinDto>fetch("school levels", levelService == null ? null : () -> levelService.findAllList().getBody()),
                AdmissionLookups.<AdmissionProspectGroupMinDto>fetch("prospect groups", groupService == null ? null : () -> groupService.findAllList().getBody()));
    }

    private static <T> List<T> fetch(String what, Supplier<List<T>> loader) {
        if (loader == null) {
            return Collections.emptyList();
        }
        try {
            List<T> list = loader.get();
            return list == null ? Collections.emptyList() : list;
        } catch (Exception e) {
            log.warn("Cannot load {} for the admission screens", what, e);
            return Collections.emptyList();
        }
    }

    private static <T> String label(List<T> items, Function<T, String> keyOf, Function<T, String> nameOf,
                                    String key) {
        if (key == null || key.isBlank()) {
            return "-";
        }
        return items.stream().filter(item -> key.equals(keyOf.apply(item))).findFirst()
                .map(nameOf).filter(name -> !name.isBlank()).orElse(key);
    }

    public static String staffName(StaffMinDto member) {
        String first = member.getFirstName() == null ? "" : member.getFirstName();
        String last = member.getLastName() == null ? "" : member.getLastName();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? (member.getCode() == null ? "" : member.getCode()) : name;
    }

    /**
     * Reloads the groups, so a group created since the screen opened is offered (the staff and the levels change
     * rarely and are not reloaded).
     */
    public void reloadGroups(AdmissionProspectGroupServiceApi groupService) {
        groups = fetch("prospect groups", groupService == null ? null : () -> groupService.findAllList().getBody());
    }

    public List<StaffMinDto> staff() {
        return staff;
    }

    public List<SchoolLevelMinDto> levels() {
        return levels;
    }

    public List<AdmissionProspectGroupMinDto> groups() {
        return groups;
    }

    public String staffLabel(String code) {
        return label(staff, StaffMinDto::getCode, AdmissionLookups::staffName, code);
    }

    public String levelLabel(String code) {
        return label(levels, SchoolLevelMinDto::getCode, level -> level.getName() == null ? "" : level.getName(), code);
    }

    public String groupLabel(Long id) {
        return id == null ? "-" : label(groups, group -> String.valueOf(group.getId()),
                group -> group.getGroupName() == null ? "" : group.getGroupName(), String.valueOf(id));
    }
}
