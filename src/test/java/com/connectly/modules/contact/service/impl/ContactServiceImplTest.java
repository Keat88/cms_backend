package com.connectly.modules.contact.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.connectly.common.enums.Role;
import com.connectly.common.enums.UserStatus;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.contact.dto.request.CreateContactRequest;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

class ContactServiceImplTest {

    ContactRepository contactRepository = mock(ContactRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    ContactServiceImpl service = new ContactServiceImpl(contactRepository, userRepository, categoryRepository);

    @Test
    void adminCannotCreateContact() {
        User admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@test.com");
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(admin));

        CreateContactRequest req = new CreateContactRequest();
        req.setFullName("John");
        assertThrows(AccessDeniedException.class, () -> service.createContact("admin@test.com", req));
        verify(contactRepository, never()).save(any());
    }
}
