package com.connectly.modules.note.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.enums.Role;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.contact.entity.Contact;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.note.dto.request.NoteRequest;
import com.connectly.modules.note.dto.response.NoteResponse;
import com.connectly.modules.note.entity.Note;
import com.connectly.modules.note.mapper.NoteMapper;
import com.connectly.modules.note.repository.NoteRepository;
import com.connectly.modules.note.service.NoteService;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public NoteServiceImpl(NoteRepository noteRepository, ContactRepository contactRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    @Override
    public NoteResponse create(String email, Long contactId, NoteRequest request) {
        User current = currentUser(email);
        requireUser(current);
        Contact contact = ownedContact(current.getId(), contactId);
        Note note = new Note();
        note.setContact(contact);
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
        return NoteMapper.toResponse(noteRepository.save(note));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponse> getByContact(String email, Long contactId) {
        User current = currentUser(email);
        requireUser(current);
        ownedContact(current.getId(), contactId);
        return noteRepository.findByContactIdOrderByCreatedAtDesc(contactId).stream().map(NoteMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NoteResponse getById(String email, Long id) {
        User current = currentUser(email);
        requireUser(current);
        Note note = noteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Note not found"));
        if (!note.getContact().getUser().getId().equals(current.getId())) {
            throw new ResourceNotFoundException("Note not found");
        }
        return NoteMapper.toResponse(note);
    }

    @Override
    public NoteResponse update(String email, Long id, NoteRequest request) {
        User current = currentUser(email);
        requireUser(current);
        Note note = noteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Note not found"));
        if (!note.getContact().getUser().getId().equals(current.getId())) {
            throw new ResourceNotFoundException("Note not found");
        }
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
        return NoteMapper.toResponse(noteRepository.save(note));
    }

    @Override
    public void delete(String email, Long id) {
        User current = currentUser(email);
        requireUser(current);
        Note note = noteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Note not found"));
        if (!note.getContact().getUser().getId().equals(current.getId())) {
            throw new ResourceNotFoundException("Note not found");
        }
        noteRepository.delete(note);
    }

    private Contact ownedContact(Long userId, Long contactId) {
        return contactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void requireUser(User user) {
        if (user.getRole() == Role.ADMIN) throw new AccessDeniedException("Admins do not manage personal notes");
    }
}
