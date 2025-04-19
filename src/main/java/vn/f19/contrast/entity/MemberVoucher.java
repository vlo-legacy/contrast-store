package vn.f19.contrast.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "member_vouchers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberVoucher extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = false)
    private Voucher voucher;

    @Column(length = 20, unique = true)
    private String code;

    @Column(nullable = false)
    private LocalDateTime issueDate;

    private LocalDateTime usedDate;

    @Column(nullable = false)
    private Boolean isUsed;

    private String usageReference;
} 