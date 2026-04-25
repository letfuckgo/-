package com.library.controller;

import com.library.converter.ReaderConverter;
import com.library.dto.ReaderDTO;
import com.library.dto.request.ReaderLoginRequest;
import com.library.dto.request.ReaderRegisterRequest;
import com.library.dto.request.ReaderUpdateRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.PageResult;
import com.library.entity.Reader;
import com.library.entity.enums.ReaderRole;
import com.library.security.AccessControlService;
import com.library.dao.ReaderRepository;
import com.library.exception.ResourceNotFoundException;
import com.library.service.ReaderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 读者注册/登录（匿名）；个人资料需读者账号；分页列表仅管理员。
 */
@RestController
@RequestMapping("/api/readers")
@Validated
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderService readerService;
    private final ReaderConverter readerConverter;
    private final AccessControlService accessControl;
    private final ReaderRepository readerRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<PageResult<ReaderDTO>> page(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok(PageResult.map(readerService.pageReaders(pageable), readerConverter::toDTO));
    }

    @PostMapping("/register")
    public ApiResponse<ReaderDTO> register(@Valid @RequestBody ReaderRegisterRequest req) {
        Reader reader = readerService.register(
                req.getUsername(),
                req.getPassword(),
                req.getPhone(),
                req.getEmail(),
                ReaderRole.读者
        );
        return ApiResponse.ok(readerConverter.toDTO(reader));
    }

    @PostMapping("/login")
    public ApiResponse<ReaderDTO> login(@Valid @RequestBody ReaderLoginRequest req) {
        ReaderDTO dto = readerService.loginAsDto(req.getUsername(), req.getPassword());
        return ApiResponse.ok(dto);
    }

    @GetMapping("/me")
    public ApiResponse<ReaderDTO> me() {
        long id = accessControl.requireReaderAccount();
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("读者不存在: " + id));
        return ApiResponse.ok(readerConverter.toDTO(reader));
    }

    @PutMapping("/me")
    public ApiResponse<ReaderDTO> updateMe(@Valid @RequestBody ReaderUpdateRequest req) {
        long id = accessControl.requireReaderAccount();
        Reader reader = readerService.updateProfile(id, req.getPhone(), req.getEmail());
        return ApiResponse.ok(readerConverter.toDTO(reader));
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'SUPER_ADMIN')")
    public ApiResponse<Void> deleteReader(@PathVariable Long id) {
        readerService.deleteReader(id);
        return ApiResponse.ok(null);
    }
}
