package com.callcenter.backend.repository;

import com.callcenter.backend.entity.CallEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CallEventRepository extends JpaRepository<CallEvent, Long> {

    boolean existsByEventId(String eventId);

    List<CallEvent> findByRunIdOrderByOccurredAtAscIdAsc(String runId);
}