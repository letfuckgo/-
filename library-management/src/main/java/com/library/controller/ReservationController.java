package com.library.controller;

import com.library.converter.ReservationConverter;
import com.library.dto.ReservationDTO;
import com.library.dto.request.ReservationRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.PageResult;
import com.library.entity.Reservation;
import com.library.security.AccessControlService;
import com.library.security.LibraryUserDetails;
import com.library.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 预约：创建/取消；处理预约仅管理员。
 */
@RestController
@RequestMapping("/api/reservations")
@Validated
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final ReservationConverter reservationConverter;
    private final AccessControlService accessControl;

    @PostMapping
    public ApiResponse<ReservationDTO> reserve(@Valid @RequestBody ReservationRequest req) {
        long readerId = accessControl.resolveReaderIdForReservation(req.getReaderId());
        int hours = req.getHoldHours() == null ? 0 : req.getHoldHours();
        Reservation r = reservationService.reserve(readerId, req.getBookId(), hours);
        return ApiResponse.ok(reservationConverter.toDTO(r));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<ReservationDTO> cancel(@PathVariable Long id) {
        LibraryUserDetails u = accessControl.currentUser();
        boolean staff = u.isStaff();
        Long requesterReaderId = u.getReaderId();
        Reservation r = reservationService.cancel(requesterReaderId, id, staff);
        return ApiResponse.ok(reservationConverter.toDTO(r));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<ReservationDTO> process(@PathVariable Long id) {
        Reservation r = reservationService.processReservation(id);
        return ApiResponse.ok(reservationConverter.toDTO(r));
    }

    @GetMapping("/reader/{readerId}")
    public ApiResponse<PageResult<ReservationDTO>> pageByReader(
            @PathVariable Long readerId,
            @PageableDefault(size = 10, sort = "reserveTime", direction = Sort.Direction.DESC) Pageable pageable) {
        accessControl.checkSelfOrStaff(readerId);
        return ApiResponse.ok(PageResult.map(
                reservationService.pageByReader(readerId, pageable),
                reservationConverter::toDTO));
    }
}
