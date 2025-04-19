package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.MemberVoucher;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberVoucherRepository extends JpaRepository<MemberVoucher, Long> {
    List<MemberVoucher> findByMemberIdAndIsUsedFalse(Long memberId);
    Optional<MemberVoucher> findByIdAndMemberIdAndIsUsedFalse(Long id, Long memberId);
    Optional<MemberVoucher> findByCodeAndIsUsedFalse(String code);
} 