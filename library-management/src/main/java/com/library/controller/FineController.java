package com.library.controller;

import com.library.converter.FineConverter;
import com.library.dto.FineDTO;
import com.library.dto.response.ApiResponse;
import com.library.entity.Fine;
import com.library.security.AccessControlService;
import com.library.service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 罚款查询与支付：按读者维度需本人或管理员。
 */
@RestController
@RequestMapping("/api/fines")
@Validated
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;
    private final FineConverter fineConverter;
    private final AccessControlService accessControl;

    @GetMapping("/reader/{readerId}")
    public ApiResponse<List<FineDTO>> listByReader(@PathVariable Long readerId) {
        accessControl.checkSelfOrStaff(readerId);
        List<Fine> list = fineService.listByReader(readerId);
        return ApiResponse.ok(fineConverter.toDTOList(list));
    }

    @GetMapping("/reader/{readerId}/unpaid")
    public ApiResponse<List<FineDTO>> listUnpaid(@PathVariable Long readerId) {
        accessControl.checkSelfOrStaff(readerId);
        List<Fine> list = fineService.listUnpaidByReader(readerId);
        return ApiResponse.ok(fineConverter.toDTOList(list));
    }

    @PostMapping("/reader/{readerId}/pay/{fineId}")
    public ApiResponse<FineDTO> pay(@PathVariable Long readerId, @PathVariable Long fineId) {
        accessControl.checkSelfOrStaff(readerId);
        Fine fine = fineService.payFine(readerId, fineId);
        return ApiResponse.ok(fineConverter.toDTO(fine));
    }
}
