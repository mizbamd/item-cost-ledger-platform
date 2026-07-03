package io.reference.cost.readmodel;

import org.springframework.data.cassandra.repository.CassandraRepository;

public interface CostCurrentRepository extends CassandraRepository<CostCurrentEntity, ClubItemKey> {
}
