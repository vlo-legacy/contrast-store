package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.constant.VoucherStatus;
import vn.f19.contrast.entity.MemberVoucher;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberVoucherRepository extends JpaRepository<MemberVoucher, Long> {
    List<MemberVoucher> findByMemberIdAndStatus(Long memberId, VoucherStatus status);
    Optional<MemberVoucher> findByIdAndMemberIdAndStatus(Long id, Long memberId, VoucherStatus status);
    Optional<MemberVoucher> findByCodeAndStatus(String code, VoucherStatus status);
} 