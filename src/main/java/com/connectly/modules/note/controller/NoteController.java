package com.connectly.modules.note.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.note.dto.request.NoteRequest;
import com.connectly.modules.note.dto.response.NoteResponse;
import com.connectly.modules.note.service.NoteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping("/contacts/{contactId}/notes")
    public ResponseEntity<ApiResponse<NoteResponse>> create(Authentication auth, @PathVariable Long contactId,
            @Valid @RequestBody NoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Note created successfully",
                noteService.create(auth.getName(), contactId, request)));
    }

    @GetMapping("/contacts/{contactId}/notes")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getByContact(Authentication auth, @PathVariable Long contactId) {
        return ResponseEntity.ok(ApiResponse.success("Notes retrieved successfully",
                noteService.getByContact(auth.getName(), contactId)));
    }

    @GetMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NoteResponse>> getById(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Note retrieved successfully",
                noteService.getById(auth.getName(), id)));
    }

    @PutMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NoteResponse>> update(Authentication auth, @PathVariable Long id,
            @Valid @RequestBody NoteRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Note updated successfully",
                noteService.update(auth.getName(), id, request)));
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(Authentication auth, @PathVariable Long id) {
        noteService.delete(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Note deleted successfully", null));
    }
}
