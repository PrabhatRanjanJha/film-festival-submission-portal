package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Entry;
import com.devconnect.DevConnect.model.EntryStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EntryRepository extends JpaRepository<Entry, Long> {

    List<Entry> findByFilmmakerIdOrderById(Long filmmakerId);

    /** Row lock: publish, score, assign and decide on one entry run one at a time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Entry e where e.id = :id")
    Optional<Entry> findForUpdate(@Param("id") Long id);

    // Drafts are never returned to organizers.
    @Query("""
            select e from Entry e
            where e.festival.id = :festivalId
              and e.status <> com.devconnect.DevConnect.model.EntryStatus.DRAFT
              and (:category is null or lower(e.category) = :category)
              and (:status is null or e.status = :status)
              and (:reviewStatus is null
                or (:reviewStatus = 'UNASSIGNED' and not exists
                      (select a.id from ReviewAssignment a where a.entry = e))
                or (:reviewStatus = 'PENDING' and exists
                      (select a.id from ReviewAssignment a where a.entry = e and a.score is null))
                or (:reviewStatus = 'REVIEWED' and exists
                      (select a.id from ReviewAssignment a where a.entry = e)
                    and not exists
                      (select a.id from ReviewAssignment a where a.entry = e and a.score is null)))
            order by e.id
            """)
    List<Entry> search(@Param("festivalId") Long festivalId,
                       @Param("category") String category,
                       @Param("status") EntryStatus status,
                       @Param("reviewStatus") String reviewStatus);
}