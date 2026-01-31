package com.lablinkpro.lablink.infra.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InboundMessageRepository extends JpaRepository<InboundMessageEntity, UUID> {
    Page<InboundMessageEntity> findAllByOrderByReceivedAtDesc(Pageable pageable);
}
