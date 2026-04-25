package com.library.security;

import com.library.dao.BorrowRepository;
import com.library.entity.Borrow;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * 读者仅能操作/查询本人数据；管理员（LIBRARIAN / SUPER_ADMIN / ADMIN）可查全部。
 */
@Service
@RequiredArgsConstructor
public class AccessControlService {

    private final BorrowRepository borrowRepository;

    public LibraryUserDetails currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof LibraryUserDetails u)) {
            throw new BusinessException("UNAUTHORIZED", "未登录");
        }
        return u;
    }

    /** 读者中心接口：必须已登录读者账号（非纯 admin 表账号） */
    public long requireReaderAccount() {
        LibraryUserDetails u = currentUser();
        if (u.getReaderId() == null) {
            throw new BusinessException("FORBIDDEN", "请使用读者账号访问该接口");
        }
        return u.getReaderId();
    }

    public void checkStaff() {
        if (!currentUser().isStaff()) {
            throw new BusinessException("FORBIDDEN", "需要管理员权限");
        }
    }

    /** 查询某读者借阅/预约/罚款等：本人或管理员 */
    public void checkSelfOrStaff(Long readerId) {
        LibraryUserDetails u = currentUser();
        if (u.isStaff()) {
            return;
        }
        if (u.getReaderId() != null && u.getReaderId().equals(readerId)) {
            return;
        }
        throw new BusinessException("FORBIDDEN", "无权查看该读者的数据");
    }

    /**
     * 预约：规则同借书（读者默认本人；管理员指定 readerId）。
     */
    public long resolveReaderIdForReservation(Long readerIdInRequest) {
        return resolveReaderIdForBorrow(readerIdInRequest);
    }

    /**
     * 借书：读者只能为自己借；管理员必须指定 readerId。
     */
    public long resolveReaderIdForBorrow(Long readerIdInRequest) {
        LibraryUserDetails u = currentUser();
        if (u.isStaff()) {
            if (readerIdInRequest == null) {
                throw new BusinessException("INVALID_PARAM", "管理员代借时需指定 readerId");
            }
            return readerIdInRequest;
        }
        if (u.getReaderId() == null) {
            throw new BusinessException("FORBIDDEN", "需要读者账号");
        }
        if (readerIdInRequest != null && !readerIdInRequest.equals(u.getReaderId())) {
            throw new BusinessException("FORBIDDEN", "读者只能为自己发起借阅");
        }
        return u.getReaderId();
    }

    /**
     * 还书：读者只能还自己的单；管理员代还时自动取该借阅记录上的 readerId。
     */
    public long resolveReaderIdForReturn(Long borrowId) {
        LibraryUserDetails u = currentUser();
        Borrow borrow = borrowRepository.findBorrowDetailById(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("借阅记录不存在: " + borrowId));
        if (u.isStaff()) {
            return borrow.getReader().getId();
        }
        if (u.getReaderId() == null) {
            throw new BusinessException("FORBIDDEN", "需要读者账号");
        }
        if (!borrow.getReader().getId().equals(u.getReaderId())) {
            throw new BusinessException("FORBIDDEN", "无权归还该借阅记录");
        }
        return u.getReaderId();
    }
}
