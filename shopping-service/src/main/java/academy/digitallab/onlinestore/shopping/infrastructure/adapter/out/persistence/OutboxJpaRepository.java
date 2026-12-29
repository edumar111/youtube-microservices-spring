package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;

public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, Long> {

    @Modifying
    @Query("delete from OutboxEventEntity e where e.createdAt < :limit")
    int deleteCreatedBefore(Instant limit);
}
