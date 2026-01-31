package com.lablinkpro.lablink.infra.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface Hl7MessageRepository extends JpaRepository<Hl7MessageEntity, UUID> {
}
