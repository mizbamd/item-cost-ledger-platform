package io.reference.cost.eventstore;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.util.Optional;

public interface CostEventRepository extends CassandraRepository<CostEventEntity, String> {

    @Query("SELECT MAX(version) FROM cost_events WHERE stream_id = ?0")
    Optional<Integer> findMaxVersion(String streamId);
}
