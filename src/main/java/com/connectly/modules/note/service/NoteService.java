package com.connectly.modules.note.service;

import java.util.List;

import com.connectly.modules.note.dto.request.NoteRequest;
import com.connectly.modules.note.dto.response.NoteResponse;

public interface NoteService {
    NoteResponse create(String email, Long contactId, NoteRequest request);
    List<NoteResponse> getByContact(String email, Long contactId);
    NoteResponse getById(String email, Long id);
    NoteResponse update(String email, Long id, NoteRequest request);
    void delete(String email, Long id);
}
