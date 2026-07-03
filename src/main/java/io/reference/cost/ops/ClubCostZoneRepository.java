package io.reference.cost.ops;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClubCostZoneRepository extends JpaRepository<ClubCostZoneEntity, Integer> {

    Optional<ClubCostZoneEntity> findByClubNbr(int clubNbr);
}
