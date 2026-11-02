package eu.isygoit.ui.edyra.pilot.views.schoollife.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.StudentPicker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.Consumer;

@Slf4j
public final class SchoolLifeRecordFormDialog<T> extends PilotActionDialog {

    @FunctionalInterface
    public interface FormConfigurer<T> {
        void configure(SchoolLifeRecordFormDialog<T> dialog, FormLayout form);
    }

    private final String keyPrefix;
    private final boolean creating;
    private final T value;
    private final Binder<T> binder;
    private final Function<T, ResponseEntity<T>> createAction;
    private final BiFunction<Long, T, ResponseEntity<T>> updateAction;
    private final Consumer<Boolean> loading;
    private final Function<T, Long> idGetter;

    public SchoolLifeRecordFormDialog(String keyPrefix, String sectionKey, VaadinIcon icon, Class<T> beanType,
                                      T original, Supplier<T> factory,
                                      Function<T, ResponseEntity<T>> createAction,
                                      BiFunction<Long, T, ResponseEntity<T>> updateAction,
                                      Consumer<Boolean> loading, Function<T, Long> idGetter, Runnable onSuccess,
                                      FormConfigurer<T> formConfigurer) {
        super(I18n.t(keyPrefix + (original == null ? ".dialog.create.title" : ".dialog.update.title")),
                onSuccess);
        this.keyPrefix = keyPrefix;
        this.creating = original == null;
        this.value = creating ? factory.get() : original;
        this.createAction = createAction;
        this.updateAction = updateAction;
        this.loading = loading;
        this.idGetter = idGetter;
        this.binder = new Binder<>(beanType);

        setOkButtonText(I18n.t(keyPrefix + (creating
                ? ".dialog.create.button" : ".dialog.update.button")));
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);
        FormLayout form = PilotDialogLayout.responsiveForm();
        formConfigurer.configure(this, form);
        var section = PilotDialogLayout.section(I18n.t(sectionKey), icon);
        section.add(form);
        add(section);
        binder.readBean(value);
    }

    public TextField addTextField(FormLayout form, String property, String labelKey,
                                  String requiredMessageKey, int maxLength) {
        TextField field = new TextField(I18n.t(labelKey));
        field.setMaxLength(maxLength);
        field.setWidthFull();
        if (requiredMessageKey != null) {
            field.setRequired(true);
            binder.forField(field).asRequired(I18n.t(requiredMessageKey)).bind(property);
        } else {
            binder.forField(field).bind(property);
        }
        form.add(field);
        return field;
    }

    public ComboBox<StudentMinDto> addStudentField(FormLayout form, String property, String labelKey,
                                                   String requiredMessageKey, StudentServiceApi studentService) {
        ComboBox<StudentMinDto> field = StudentPicker.create(studentService, labelKey);
        var binding = binder.forField(field);
        if (requiredMessageKey != null) {
            binding = binding.asRequired(I18n.t(requiredMessageKey));
        }
        binding.withConverter(
                (StudentMinDto student) -> student == null ? null : student.getCode(),
                (String code) -> code == null || code.isBlank()
                        ? null : StudentPicker.findByCode(studentService, code).orElse(null),
                I18n.t("student.lookup.notFound")
        ).bind(property);
        form.add(field);
        return field;
    }

    public TextArea addTextArea(FormLayout form, String property, String labelKey, int maxLength) {
        TextArea field = PilotDialogLayout.tall(new TextArea(I18n.t(labelKey)));
        field.setMaxLength(maxLength);
        field.setWidthFull();
        binder.forField(field).bind(property);
        form.add(field);
        return field;
    }

    public TextArea addRequiredTextArea(FormLayout form, String property, String labelKey,
                                        String requiredMessageKey, int maxLength) {
        TextArea field = PilotDialogLayout.tall(new TextArea(I18n.t(labelKey)));
        field.setMaxLength(maxLength);
        field.setWidthFull();
        binder.forField(field).asRequired(I18n.t(requiredMessageKey)).bind(property);
        form.add(field);
        return field;
    }

    public DatePicker addDatePicker(FormLayout form, String property, String labelKey,
                                    String requiredMessageKey) {
        DatePicker field = new DatePicker(I18n.t(labelKey));
        field.setWidthFull();
        binder.forField(field).asRequired(I18n.t(requiredMessageKey)).bind(property);
        form.add(field);
        return field;
    }

    public NumberField addNumberField(FormLayout form, String property, String labelKey) {
        NumberField field = new NumberField(I18n.t(labelKey));
        field.setWidthFull();
        binder.forField(field).bind(property);
        form.add(field);
        return field;
    }

    public IntegerField addIntegerField(FormLayout form, String property, String labelKey,
                                        String requiredMessageKey) {
        IntegerField field = new IntegerField(I18n.t(labelKey));
        field.setWidthFull();
        binder.forField(field).asRequired(I18n.t(requiredMessageKey)).bind(property);
        form.add(field);
        return field;
    }

    public BigDecimalField addBigDecimalField(FormLayout form, String property, String labelKey,
                                              String requiredMessageKey) {
        return addBigDecimalField(form, property, labelKey, requiredMessageKey, null, null);
    }

    public BigDecimalField addBigDecimalField(FormLayout form, String property, String labelKey,
                                              String requiredMessageKey, BigDecimal minimum,
                                              String minimumMessageKey) {
        BigDecimalField field = new BigDecimalField(I18n.t(labelKey));
        field.setWidthFull();
        var binding = binder.forField(field).asRequired(I18n.t(requiredMessageKey));
        if (minimum != null) {
            binding = binding.withValidator(value -> value == null || value.compareTo(minimum) >= 0,
                    I18n.t(minimumMessageKey));
        }
        binding.bind(property);
        form.add(field);
        return field;
    }

    public Checkbox addCheckbox(FormLayout form, String property, String labelKey) {
        Checkbox field = new Checkbox(I18n.t(labelKey));
        binder.forField(field).bind(property);
        form.add(field);
        return field;
    }

    public <E extends Enum<E>> ComboBox<E> addEnumField(FormLayout form, String property, String labelKey,
                                                       String requiredMessageKey, Class<E> enumType,
                                                       String translationPrefix) {
        ComboBox<E> field = new ComboBox<>(I18n.t(labelKey));
        field.setItems(enumType.getEnumConstants());
        field.setItemLabelGenerator(value -> I18n.t(translationPrefix + value.name()));
        field.setWidthFull();
        binder.forField(field).asRequired(I18n.t(requiredMessageKey)).bind(property);
        form.add(field);
        return field;
    }

    @Override
    protected boolean onOk() {
        try {
            binder.writeBean(value);
            loading.accept(true);
            ResponseEntity<T> response = creating
                    ? createAction.apply(value)
                    : updateAction.apply(idGetter.apply(value), value);
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t(keyPrefix + (creating
                        ? ".dialog.create.error" : ".dialog.update.error"),
                        response == null ? "no response" : "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t(keyPrefix + (creating
                    ? ".dialog.create.success" : ".dialog.update.success")));
            return true;
        } catch (ValidationException exception) {
            append(I18n.t(keyPrefix + ".dialog.validation.error"));
            return false;
        } catch (Exception exception) {
            log.error("Cannot save school-life record {}", keyPrefix, exception);
            append(I18n.t(keyPrefix + (creating
                    ? ".dialog.create.error" : ".dialog.update.error"), exception.getMessage()));
            return false;
        } finally {
            loading.accept(false);
        }
    }

}
