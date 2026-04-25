package com.library.controller;

import com.library.converter.BorrowConverter;
import com.library.dto.BorrowDTO;
import com.library.dto.request.BorrowRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.PageResult;
import com.library.entity.Borrow;
import com.library.exception.BusinessException;
import com.library.security.AccessControlService;
import com.library.security.LibraryUserDetails;
import com.library.service.BorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅：读者自助或管理员代操作；列表分页。
 */
@RestController
@RequestMapping("/api/borrows")
@Validated
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final BorrowConverter borrowConverter;
    private final AccessControlService accessControl;

    @PostMapping
    public ApiResponse<BorrowDTO> borrow(@Valid @RequestBody BorrowRequest req) {
        long readerId = accessControl.resolveReaderIdForBorrow(req.getReaderId());
        int days = req.getBorrowDays() == null ? 0 : req.getBorrowDays();
        Borrow borrow = borrowService.borrowBook(readerId, req.getBookId(), days);
        return ApiResponse.ok(borrowConverter.toDTO(borrow));
    }

    @PostMapping("/{borrowId}/return")
    public ApiResponse<BorrowDTO> returnBook(@PathVariable Long borrowId) {
        long readerId = accessControl.resolveReaderIdForReturn(borrowId);
        Borrow borrow = borrowService.returnBook(readerId, borrowId);
        return ApiResponse.ok(borrowConverter.toDTO(borrow));
    }

    @GetMapping("/reader/{readerId}")
    public ApiResponse<PageResult<BorrowDTO>> pageByReader(
            @PathVariable Long readerId,
            @PageableDefault(size = 10, sort = "borrowTime", direction = Sort.Direction.DESC) Pageable pageable) {
        accessControl.checkSelfOrStaff(readerId);
        return ApiResponse.ok(PageResult.map(
                borrowService.pageByReader(readerId, pageable),
                borrowConverter::toDTO));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PageResult<BorrowDTO>> getMyBorrows(
            @AuthenticationPrincipal LibraryUserDetails user,
            @PageableDefault(size = 10, sort = "borrowTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Long readerId = user.getReaderId();
        if (readerId == null) {
            throw new BusinessException("NOT_READER", "当前用户不是读者，无法查看借阅记录");
        }
        return ApiResponse.ok(PageResult.map(
                borrowService.pageByReader(readerId, pageable),
                borrowConverter::toDTO));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<PageResult<BorrowDTO>> getAllBorrows(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "borrowTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Borrow> page;
        if (status != null && !status.isBlank()) {
            page = borrowService.findByStatus(status, pageable);
        } else {
            page = borrowService.findAll(pageable);
        }
        return ApiResponse.ok(PageResult.map(page, borrowConverter::toDTO));
    }

}
