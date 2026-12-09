package com.fhtechnikum.toogodtogo_clone.controller;

import com.fhtechnikum.toogodtogo_clone.dto.ReservationCreationDto;
import com.fhtechnikum.toogodtogo_clone.dto.ReservationDto;
import com.fhtechnikum.toogodtogo_clone.dto.ReservationUpdateDto;
import com.fhtechnikum.toogodtogo_clone.service.ReservationService;
import com.fhtechnikum.toogodtogo_clone.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reservations")
@CrossOrigin
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<ReservationDto> readAll() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ReservationDto read(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return reservationService.findById(id, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto create(@RequestBody @Valid ReservationCreationDto dto,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        return reservationService.create(dto, principal.getId());
    }

    // change the status, for example to PICKED_UP or CANCELLED
    @PutMapping("/{id}")
    public ReservationDto update(@PathVariable UUID id, @RequestBody @Valid ReservationUpdateDto dto,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        return reservationService.updateStatus(id, dto, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        reservationService.delete(id, principal);
    }
}
