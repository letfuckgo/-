package com.library.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.library.entity.enums.ReaderRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 读者（密码为 MD5 存储；序列化时隐藏密码）。
 */
@Entity
@Table(name = "reader")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    /** MD5 摘要（32 位十六进制）；JSON 响应中不返回 */
    @JsonIgnore
    @Column(nullable = false, length = 64)
    private String password;

    @Column(length = 20)
    private String phone;

    @Column(length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ReaderRole role;

    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @OneToMany(mappedBy = "reader", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Borrow> borrows = new ArrayList<>();

    @OneToMany(mappedBy = "reader", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (role == null) {
            role = ReaderRole.读者;
        }
    }
}
