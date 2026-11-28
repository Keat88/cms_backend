package com.connectly.modules.note.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connectly.modules.note.entity.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByContactIdOrderByCreatedAtDesc(Long contactId);
    Optional<Note> findByIdAndContactId(Long id, Long contactId);
}
