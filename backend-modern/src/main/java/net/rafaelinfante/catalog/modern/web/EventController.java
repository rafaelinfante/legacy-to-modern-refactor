package net.rafaelinfante.catalog.modern.web;

import net.rafaelinfante.catalog.modern.outbox.OutboxEventRepository;
import net.rafaelinfante.catalog.modern.outbox.OutboxStatus;
import net.rafaelinfante.catalog.modern.web.dto.EventResponse;
import net.rafaelinfante.catalog.modern.web.mapper.CatalogMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only window onto the transactional outbox. Modern-only — the legacy app has no such seam,
 * so this endpoint is outside the shared API contract.
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final OutboxEventRepository outbox;
    private final CatalogMapper mapper;

    public EventController(OutboxEventRepository outbox, CatalogMapper mapper) {
        this.outbox = outbox;
        this.mapper = mapper;
    }

    @GetMapping
    public List<EventResponse> recent(@RequestParam(required = false) OutboxStatus status) {
        List<net.rafaelinfante.catalog.modern.outbox.OutboxEvent> events =
                (status == null) ? outbox.findRecent() : outbox.findByStatusOrderByIdAsc(status);
        return events.stream().map(mapper::toResponse).toList();
    }
}
