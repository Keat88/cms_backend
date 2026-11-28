package com.connectly.modules.note.mapper;

import com.connectly.modules.note.dto.response.NoteResponse;
import com.connectly.modules.note.entity.Note;

public final class NoteMapper {
    private NoteMapper() {}

    public static NoteResponse toResponse(Note note) {
        NoteResponse dto = new NoteResponse();
        dto.setId(note.getId());
        dto.setContactId(note.getContact().getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());
        return dto;
    }
}
