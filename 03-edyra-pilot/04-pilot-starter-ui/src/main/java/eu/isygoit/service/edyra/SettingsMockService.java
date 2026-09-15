package eu.isygoit.service.edyra;

import eu.isygoit.api.SettingsServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SettingsDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class SettingsMockService implements SettingsServiceApi {

    /**
     * Settings are logically a singleton, but the CRUD contract treats them
     * as a collection. We keep a list so all API methods behave consistently.
     */
    private final List<SettingsDto> settingsList = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public SettingsMockService() {
        initDefaultSettings();
    }

    // ==================================================================
    // Mock data — aligned 1:1 with {@link SettingsDto} fields
    // ==================================================================

    private void initDefaultSettings() {
        SettingsDto defaults = SettingsDto.builder()
                // ─── Localization (complement) ──────────────────────
                .timeFormat("HH:mm")

                // ─── Notifications ──────────────────────────────────
                .emailNotifications(true)
                .pushNotifications(true)
                .smsNotifications(false)
                .notificationLevel("ALL")
                .emailSender("noreply@edyra-education.com")
                .emailReplyTo("contact@edyra-education.com")
                .smsProvider("Twilio")
                .smsApiKey("")

                // ─── Security ───────────────────────────────────────
                .sessionTimeoutMinutes(30)
                .maxLoginAttempts(5)
                .twoFactorAuthRequired(false)
                .passwordPolicy("MEDIUM")
                .passwordMinLength(8)
                .requireSpecialChar(true)
                .requireNumber(true)
                .requireUppercase(true)
                .lockoutDurationMinutes(15)

                // ─── Integrations ───────────────────────────────────
                .apiKey("")
                .apiSecret("")
                .webhookUrl("")
                .externalSystem("")
                .syncEnabled(false)
                .syncFrequency("DAILY")
                .syncEndpoint("")
                .allowPublicApi(false)

                // ─── Reports ────────────────────────────────────────
                .defaultReportFormat("PDF")
                .defaultTemplate("standard")
                .autoGenerateReports(true)
                .reportFooter("Généré par EDYRA PILOT")
                .includeSchoolLogoInReport(true)
                .reportWatermark("")

                // ─── User Interface ─────────────────────────────────
                .defaultTheme("LIGHT")
                .compactLayout(false)
                .showTips(true)
                .menuCollapseMode("AUTO")

                // ─── Advanced / System ──────────────────────────────
                .debugMode(false)
                .logLevel("INFO")
                .enableAuditTrail(true)
                .dataRetentionDays(365)
                .backupSchedule("DAILY")
                .systemEmail("admin@edyra-education.com")
                .enableCaching(true)

                // ─── Extensibility ──────────────────────────────────
                .extraSettings(new HashMap<>())
                .build();

        defaults.setId(idGenerator.getAndIncrement());
        settingsList.add(defaults);
    }

    // ==================================================================
    // IMappedCrudFetchApi
    // ==================================================================

    @Override
    public ResponseEntity<List<SettingsDto>> findAllList() {
        return ResponseEntity.ok(settingsList.stream()
                .map(this::copy)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<SettingsDto>> findAllListFull() {
        return ResponseEntity.ok(settingsList.stream()
                .map(this::copy)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAll(Integer page, Integer size) {
        List<SettingsDto> list = settingsList.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAllFull(Integer page, Integer size) {
        List<SettingsDto> list = settingsList.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<SettingsDto> findById(Long id) {
        return settingsList.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .map(s -> ResponseEntity.ok(copy(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) settingsList.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SettingsDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Mock: ignore criteria, return all
        List<SettingsDto> filtered = settingsList.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new HashMap<>();
        criteria.put("timeFormat", "String (exact match)");
        criteria.put("notificationLevel", "String (exact match)");
        criteria.put("passwordPolicy", "String (exact match)");
        criteria.put("defaultTheme", "String (exact match)");
        criteria.put("defaultReportFormat", "String (exact match)");
        criteria.put("syncFrequency", "String (exact match)");
        criteria.put("logLevel", "String (exact match)");
        criteria.put("backupSchedule", "String (exact match)");
        criteria.put("maintenanceMode", "N/A — not present on SettingsDto");
        return ResponseEntity.ok(criteria);
    }

    // ==================================================================
    // IMappedCrudPersistApi
    // ==================================================================

    @Override
    public ResponseEntity<SettingsDto> create(SettingsDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        object.setId(idGenerator.getAndIncrement());
        if (object.getExtraSettings() == null) {
            object.setExtraSettings(new HashMap<>());
        }
        settingsList.add(object);
        log.info("Settings created with id={}", object.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<SettingsDto>> createBatch(List<SettingsDto> objects) {
        List<SettingsDto> created = new ArrayList<>();
        for (SettingsDto dto : objects) {
            if (dto.getId() == null || !existsById(dto.getId())) {
                dto.setId(idGenerator.getAndIncrement());
                if (dto.getExtraSettings() == null) {
                    dto.setExtraSettings(new HashMap<>());
                }
                settingsList.add(dto);
                created.add(copy(dto));
            }
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        log.info("Settings batch created: {} record(s)", created.size());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<SettingsDto> update(Long id, SettingsDto object) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        object.setId(id);
        if (object.getExtraSettings() == null) {
            object.setExtraSettings(settingsList.get(index).getExtraSettings());
        }
        settingsList.set(index, object);
        log.info("Settings updated for id={}", id);
        return ResponseEntity.ok(copy(object));
    }

    // ==================================================================
    // IMappedCrudDeleteApi
    // ==================================================================

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        settingsList.removeIf(s -> s.getId().equals(id));
        log.info("Settings deleted for id={}", id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        boolean anyRemoved = false;
        for (Long id : ids) {
            if (existsById(id)) {
                settingsList.removeIf(s -> s.getId().equals(id));
                anyRemoved = true;
            }
        }
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ==================================================================
    // Convenience helpers (kept from the original mock)
    // ==================================================================

    /**
     * Returns the current (first) settings record, or {@code null} if none exist.
     */
    public SettingsDto getSettings() {
        return settingsList.isEmpty() ? null : copy(settingsList.get(0));
    }

    /**
     * Replaces the current settings with the provided DTO.
     * If a record already exists, it is updated in place; otherwise it is created.
     */
    public void saveSettings(SettingsDto settings) {
        if (settingsList.isEmpty()) {
            settings.setId(idGenerator.getAndIncrement());
            settingsList.add(settings);
        } else {
            SettingsDto existing = settingsList.get(0);
            settings.setId(existing.getId());
            settingsList.set(0, settings);
        }
        log.info("Settings saved: {}", settings);
    }

    // ==================================================================
    // Helper methods
    // ==================================================================

    private boolean existsById(Long id) {
        return settingsList.stream().anyMatch(s -> s.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < settingsList.size(); i++) {
            if (settingsList.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Deep-ish copy of a settings record so callers cannot mutate internal state.
     * Only copies fields that actually exist on {@link SettingsDto}.
     */
    private SettingsDto copy(SettingsDto s) {
        if (s == null) {
            return null;
        }
        return SettingsDto.builder()
                .id(s.getId())

                // Localization (complement)
                .timeFormat(s.getTimeFormat())

                // Notifications
                .emailNotifications(s.isEmailNotifications())
                .pushNotifications(s.isPushNotifications())
                .smsNotifications(s.isSmsNotifications())
                .notificationLevel(s.getNotificationLevel())
                .emailSender(s.getEmailSender())
                .emailReplyTo(s.getEmailReplyTo())
                .smsProvider(s.getSmsProvider())
                .smsApiKey(s.getSmsApiKey())

                // Security
                .sessionTimeoutMinutes(s.getSessionTimeoutMinutes())
                .maxLoginAttempts(s.getMaxLoginAttempts())
                .twoFactorAuthRequired(s.isTwoFactorAuthRequired())
                .passwordPolicy(s.getPasswordPolicy())
                .passwordMinLength(s.getPasswordMinLength())
                .requireSpecialChar(s.isRequireSpecialChar())
                .requireNumber(s.isRequireNumber())
                .requireUppercase(s.isRequireUppercase())
                .lockoutDurationMinutes(s.getLockoutDurationMinutes())

                // Integrations
                .apiKey(s.getApiKey())
                .apiSecret(s.getApiSecret())
                .webhookUrl(s.getWebhookUrl())
                .externalSystem(s.getExternalSystem())
                .syncEnabled(s.isSyncEnabled())
                .syncFrequency(s.getSyncFrequency())
                .syncEndpoint(s.getSyncEndpoint())
                .allowPublicApi(s.isAllowPublicApi())

                // Reports
                .defaultReportFormat(s.getDefaultReportFormat())
                .defaultTemplate(s.getDefaultTemplate())
                .autoGenerateReports(s.isAutoGenerateReports())
                .reportFooter(s.getReportFooter())
                .includeSchoolLogoInReport(s.isIncludeSchoolLogoInReport())
                .reportWatermark(s.getReportWatermark())

                // User Interface
                .defaultTheme(s.getDefaultTheme())
                .compactLayout(s.isCompactLayout())
                .showTips(s.isShowTips())
                .menuCollapseMode(s.getMenuCollapseMode())

                // Advanced / System
                .debugMode(s.isDebugMode())
                .logLevel(s.getLogLevel())
                .enableAuditTrail(s.isEnableAuditTrail())
                .dataRetentionDays(s.getDataRetentionDays())
                .backupSchedule(s.getBackupSchedule())
                .systemEmail(s.getSystemEmail())
                .enableCaching(s.isEnableCaching())

                // Extensibility
                .extraSettings(s.getExtraSettings() == null
                        ? new HashMap<>()
                        : new HashMap<>(s.getExtraSettings()))
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> buildPaginatedResponse(
            List<T> fullList, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        int total = fullList.size();
        int fromIndex = Math.min(pageNum * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<T> content = (fromIndex < toIndex) ? fullList.subList(fromIndex, toIndex) : Collections.emptyList();
        PaginatedResponseDto<T> response = PaginatedResponseDto.<T>builder()
                .content(content)
                .pageNumber(pageNum)
                .pageSize(pageSize)
                .totalElements((long) total)
                .totalPages((int) Math.ceil((double) total / pageSize))
                .build();
        return ResponseEntity.ok(response);
    }
}