package com.lablinkpro.lablink.infra.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface Hl7SampleIndexRepository extends JpaRepository<Hl7SampleIndexEntity, UUID> {
    Optional<Hl7SampleIndexEntity> findTopBySampleIdOrderByReceivedAtDesc(String sampleId);
}
