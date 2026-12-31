package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService service;

    public MedicineController(MedicineService service) {
        this.service = service;
    }

    @GetMapping
    public List<Medicine> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Medicine> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/summary")
    public MedicineInventorySummary summary() {
        return service.summary();
    }

    @GetMapping("/search")
    public PageResponse<Medicine> search(            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "id");
        return PageResponse.of(service.search(q, pageable));
    }

    @GetMapping("/by-batch")
    public PageResponse<Medicine> byBatch(
            @RequestParam String batch,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "id");
        return PageResponse.of(service.byBatch(batch, pageable));
    }

    @GetMapping("/low-stock")
    public PageResponse<Medicine> lowStock(
            @RequestParam(defaultValue = "10") int threshold,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "quantity") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "quantity");
        return PageResponse.of(service.lowStock(threshold, pageable));
    }

    @GetMapping("/expiring")
    public PageResponse<Medicine> expiring(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "expiryDate") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "expiryDate");
        return PageResponse.of(service.expiringSoon(days, pageable));
    }

    @GetMapping("/expired")
    public PageResponse<Medicine> expired(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "expiryDate") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "quantity", "expiryDate", "createdAt"), "expiryDate");
        return PageResponse.of(service.expired(pageable));
    }

    @GetMapping("/{id}")
    public Medicine get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Medicine create(@Valid @RequestBody Medicine value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Medicine update(@PathVariable Long id, @Valid @RequestBody Medicine value) {
        return service.update(id, value);
    }

    @PatchMapping("/{id}/stock")
    public Medicine adjustStock(
            @PathVariable Long id, @Valid @RequestBody StockAdjustment adjustment) {
        return service.adjustStock(id, adjustment.delta());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
