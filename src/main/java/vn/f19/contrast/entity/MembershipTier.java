package vn.f19.contrast.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "membership_tiers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipTier extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String displayName;
    
    @Column(nullable = false)
    private Integer minCup;
    
    @Column(nullable = false)
    private Integer nextTierCup;
    
    private String description;
    
    // Order value for comparison (to replace the ordinal() method of the enum)
    @Column(nullable = false)
    private Integer orderIndex;
    
    // Static method to get the tier by cup count
    public static MembershipTier getTierByCups(int cups, Iterable<MembershipTier> tiers) {
        MembershipTier lowestTier = null;
        MembershipTier matchingTier = null;
        
        for (MembershipTier tier : tiers) {
            // Keep track of the lowest tier for fallback
            if (lowestTier == null || tier.getOrderIndex() < lowestTier.getOrderIndex()) {
                lowestTier = tier;
            }
            
            // Find the highest tier that the cup count qualifies for
            if (cups >= tier.getMinCup() && (matchingTier == null || tier.getOrderIndex() > matchingTier.getOrderIndex())) {
                matchingTier = tier;
            }
        }
        
        // Return the matching tier or the lowest tier if no match
        return matchingTier != null ? matchingTier : lowestTier;
    }
} 