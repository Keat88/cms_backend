package com.connectly.modules.contact.service.impl;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.enums.Role;
import com.connectly.common.exception.BadRequestException;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.category.entity.Category;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.contact.dto.request.CreateContactRequest;
import com.connectly.modules.contact.dto.request.UpdateContactRequest;
import com.connectly.modules.contact.dto.response.ContactDetailResponse;
import com.connectly.modules.contact.dto.response.ContactResponse;
import com.connectly.modules.contact.entity.Contact;
import com.connectly.modules.contact.mapper.ContactMapper;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.contact.service.ContactService;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ContactServiceImpl(ContactRepository contactRepository, UserRepository userRepository,
            CategoryRepository categoryRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ContactDetailResponse createContact(String email, CreateContactRequest request) {
        User current = currentUser(email);
        requireNotAdmin(current, "Admin cannot create contacts");
        Contact contact = new Contact();
        contact.setUser(current);
        applyRequest(contact, request.getFullName(), request.getPhone(), request.getEmail(), request.getAddress(),
                request.getBirthday(), request.getCompany(), request.getPhoto(), request.getDescription());
        contact.setCategories(resolveOwnedCategories(current.getId(), request.getCategoryIds()));
        return ContactMapper.toDetailResponse(contactRepository.save(contact));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContactResponse> getContacts(String email, Long categoryId, LocalDate birthday, String company, Pageable pageable) {
        User current = currentUser(email);
        Page<Contact> page = current.getRole() == Role.ADMIN
                ? contactRepository.findAllWithFilters(categoryId, birthday, blankToNull(company), pageable)
                : contactRepository.findByUserWithFilters(current.getId(), categoryId, birthday, blankToNull(company), pageable);
        return page.map(ContactMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ContactDetailResponse getContactById(String email, Long id) {
        User current = currentUser(email);
        Contact contact = getVisibleContact(current, id);
        return ContactMapper.toDetailResponse(contact);
    }

    @Override
    public ContactDetailResponse updateContact(String email, Long id, UpdateContactRequest request) {
        User current = currentUser(email);
        requireNotAdmin(current, "Admin cannot update contacts");
        Contact contact = contactRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
        applyRequest(contact, request.getFullName(), request.getPhone(), request.getEmail(), request.getAddress(),
                request.getBirthday(), request.getCompany(), request.getPhoto(), request.getDescription());
        contact.setCategories(resolveOwnedCategories(current.getId(), request.getCategoryIds()));
        return ContactMapper.toDetailResponse(contactRepository.save(contact));
    }

    @Override
    public void deleteContact(String email, Long id) {
        User current = currentUser(email);
        requireNotAdmin(current, "Admin cannot delete contacts");
        Contact contact = contactRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
        contactRepository.delete(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContactResponse> searchContacts(String email, String name, String phone, String searchEmail, String company, Pageable pageable) {
        User current = currentUser(email);
        Page<Contact> page = current.getRole() == Role.ADMIN
                ? contactRepository.searchAll(blankToNull(name), blankToNull(phone), blankToNull(searchEmail), blankToNull(company), pageable)
                : contactRepository.searchByUser(current.getId(), blankToNull(name), blankToNull(phone), blankToNull(searchEmail), blankToNull(company), pageable);
        return page.map(ContactMapper::toResponse);
    }

    private Contact getVisibleContact(User current, Long id) {
        if (current.getRole() == Role.ADMIN) {
            return contactRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
        }
        return contactRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
    }

    private Set<Category> resolveOwnedCategories(Long userId, Set<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<Category> categories = new HashSet<>(categoryRepository.findAllById(categoryIds));
        Set<Long> foundIds = categories.stream().map(Category::getId).collect(Collectors.toSet());
        for (Long requestedId : categoryIds) {
            if (!foundIds.contains(requestedId)) {
                throw new BadRequestException("Category not found: " + requestedId);
            }
        }
        boolean hasForeignCategory = categories.stream().anyMatch(c -> !c.getUser().getId().equals(userId));
        if (hasForeignCategory) {
            throw new AccessDeniedException("Cannot assign another user's category");
        }
        return categories;
    }

    private void applyRequest(Contact contact, String fullName, String phone, String cEmail, String address,
            LocalDate birthday, String company, String photo, String description) {
        contact.setFullName(fullName.trim());
        contact.setPhone(blankToNull(phone));
        contact.setEmail(blankToNull(cEmail));
        contact.setAddress(blankToNull(address));
        contact.setBirthday(birthday);
        contact.setCompany(blankToNull(company));
        contact.setPhoto(blankToNull(photo));
        contact.setDescription(blankToNull(description));
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void requireNotAdmin(User user, String message) {
        if (user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException(message);
        }
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
