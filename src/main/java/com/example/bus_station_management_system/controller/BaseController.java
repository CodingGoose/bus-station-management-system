package com.example.bus_station_management_system.controller;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.BaseFilter;
import com.example.bus_station_management_system.model.Identifiable;
import com.example.bus_station_management_system.service.BaseService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * @param <T> the entity this controller manages
 * @param <F> the filter class of its list page; Spring creates the concrete class
 *            (e.g. BusFilter for BusController) and fills it from the URL parameters
 */
public abstract class BaseController<T extends Identifiable, F extends BaseFilter> {

    protected final BaseService<T, F> service;
    protected final String folderName; // Used for URLs and HTML paths (e.g., "bus-trip")
    protected final String modelName;  // Used for Thymeleaf variables (e.g., "busTrip")
    protected final String listName;   // Used for Thymeleaf lists (e.g., "busTrips")
    protected final String entityTitle; // Used in success messages (e.g., "Bus trip")

    public BaseController(BaseService<T, F> service, String folderName, String modelName, String listName,
                          String entityTitle) {
        this.service = service;
        this.folderName = folderName;
        this.modelName = modelName;
        this.listName = listName;
        this.entityTitle = entityTitle;
    }

    protected abstract T createEmptyEntity();

    protected void addReferenceData(Model model) {
    }

    protected void addDetailsData(String id, Model model) {
    }

    // Extra data shown only on the list page (e.g. per-row counts, dropdown options of the filter form)
    protected void addListData(Model model) {
    }

    /** Section of the nav bar to highlight on every page of this controller. */
    @ModelAttribute("section")
    public String section() {
        return folderName;
    }

    /**
     * List page with the filter-and-sort form. The form is sent with GET, so its values arrive
     * as URL parameters and Spring binds them into a new F. A value that cannot be converted
     * (e.g. "abc" in a number field) is left out of the filter and reported above the table.
     */
    @GetMapping
    public String getAll(@ModelAttribute("filter") F filter, BindingResult bindingResult, Model model) {
        if (bindingResult.hasFieldErrors()) {
            String ignored = bindingResult.getFieldErrors().stream()
                    .map(BaseController::describeIgnoredValue)
                    .collect(Collectors.joining("; "));
            model.addAttribute("filterWarning", "Some filter values were ignored: " + ignored + ".");
        }
        model.addAttribute(listName, service.search(filter));
        model.addAttribute("sortOptions", service.sortOptions());
        addReferenceData(model);
        addListData(model);
        return folderName + "/index";
    }

    private static String describeIgnoredValue(FieldError error) {
        String field = error.getField().replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        return "\"" + error.getRejectedValue() + "\" is not a valid " + field;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute(modelName, createEmptyEntity());
        addReferenceData(model);
        return folderName + "/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute T entity, BindingResult bindingResult, Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return renderFormWithErrors(entity, bindingResult, model, false);
        }
        try {
            T created = service.create(entity);
            addSuccess(redirectAttributes, service.labelOf(created.getId()), "created");
            return "redirect:/" + folderName;
        } catch (ValidationException | NoSuchElementException e) {
            addExceptionError(bindingResult, e);
            return renderFormWithErrors(entity, bindingResult, model, false);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            String label = service.labelOf(id); // read before the entity (and what it refers to) is gone
            service.delete(id);
            addSuccess(redirectAttributes, label, "deleted");
        } catch (ValidationException | NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/" + folderName;
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        model.addAttribute(modelName, service.findById(id));
        addReferenceData(model);
        addDetailsData(id, model);
        return folderName + "/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        model.addAttribute(modelName, service.findById(id));
        model.addAttribute("isEdit", true);
        addReferenceData(model);
        return folderName + "/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable String id, @Valid @ModelAttribute T entity, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        entity.setId(id);
        if (bindingResult.hasErrors()) {
            return renderFormWithErrors(entity, bindingResult, model, true);
        }
        try {
            service.update(entity);
            addSuccess(redirectAttributes, service.labelOf(id), "updated");
            return "redirect:/" + folderName;
        } catch (ValidationException | NoSuchElementException e) {
            addExceptionError(bindingResult, e);
            return renderFormWithErrors(entity, bindingResult, model, true);
        }
    }

    @ExceptionHandler(NoSuchElementException.class)
    public String handleNotFound(NoSuchElementException e, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/" + folderName;
    }

    // e.g. "Bus CJ-12-ABC was created."
    private void addSuccess(RedirectAttributes redirectAttributes, String label, String action) {
        redirectAttributes.addFlashAttribute("successMessage", entityTitle + " " + label + " was " + action + ".");
    }

    private void addExceptionError(BindingResult bindingResult, RuntimeException e) {
        if (e instanceof ValidationException ve && ve.getField() != null && !ve.getField().isBlank()) {
            bindingResult.rejectValue(ve.getField(), "validation.error", ve.getMessage());
        } else {
            bindingResult.reject("validation.error", e.getMessage());
        }
    }

    private String renderFormWithErrors(T entity, BindingResult bindingResult, Model model, boolean isEdit) {
        model.addAttribute(modelName, entity);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + modelName, bindingResult);
        if (isEdit) {
            model.addAttribute("isEdit", true);
        }
        addReferenceData(model);
        return folderName + "/form";
    }
}
