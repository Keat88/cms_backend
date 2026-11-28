package com.connectly.modules.favorite.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.enums.Role;
import com.connectly.common.exception.BadRequestException;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.contact.entity.Contact;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.favorite.dto.response.FavoriteResponse;
import com.connectly.modules.favorite.entity.Favorite;
import com.connectly.modules.favorite.mapper.FavoriteMapper;
import com.connectly.modules.favorite.repository.FavoriteRepository;
import com.connectly.modules.favorite.service.FavoriteService;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ContactRepository contactRepository;

    public FavoriteServiceImpl(FavoriteRepository favoriteRepository, UserRepository userRepository,
            ContactRepository contactRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
    }

    @Override
    public FavoriteResponse addFavorite(String email, Long contactId) {
        User current = currentUser(email);
        requireUser(current);
        Contact contact = contactRepository.findByIdAndUserId(contactId, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
        if (favoriteRepository.existsByUserIdAndContactId(current.getId(), contactId)) {
            throw new BadRequestException("Contact is already in favorites");
        }
        Favorite favorite = new Favorite();
        favorite.setUser(current);
        favorite.setContact(contact);
        return FavoriteMapper.toResponse(favoriteRepository.save(favorite));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavoriteResponse> getMyFavorites(String email) {
        User current = currentUser(email);
        requireUser(current);
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(current.getId()).stream()
                .map(FavoriteMapper::toResponse).toList();
    }

    @Override
    public void removeFavorite(String email, Long contactId) {
        User current = currentUser(email);
        requireUser(current);
        Favorite favorite = favoriteRepository.findByUserIdAndContactId(current.getId(), contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite not found"));
        favoriteRepository.delete(favorite);
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void requireUser(User user) {
        if (user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Admins do not manage personal favorites");
        }
    }
}
