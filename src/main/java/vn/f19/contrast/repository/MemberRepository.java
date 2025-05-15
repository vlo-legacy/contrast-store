package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.Member;
import vn.f19.contrast.entity.MembershipTier;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByUserId(String userId);
    
    // Method to find members by their tier
    List<Member> findByTierIn(List<MembershipTier> tiers);
} 