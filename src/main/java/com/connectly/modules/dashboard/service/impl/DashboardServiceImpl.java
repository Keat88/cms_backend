package com.connectly.modules.dashboard.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.enums.UserStatus;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.contact.entity.Contact;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.dashboard.dto.response.AdminDashboardResponse;
import com.connectly.modules.dashboard.dto.response.MyRecentContactResponse;
import com.connectly.modules.dashboard.dto.response.RecentContactResponse;
import com.connectly.modules.dashboard.dto.response.RecentUserResponse;
import com.connectly.modules.dashboard.dto.response.UpcomingBirthdayResponse;
import com.connectly.modules.dashboard.dto.response.UserDashboardResponse;
import com.connectly.modules.dashboard.service.DashboardService;
import com.connectly.modules.favorite.repository.FavoriteRepository;
import com.connectly.modules.setting.repository.UserSettingRepository;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final ContactRepository contactRepository;
    private final CategoryRepository categoryRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserSettingRepository settingRepository;

    public DashboardServiceImpl(UserRepository userRepository, ContactRepository contactRepository,
            CategoryRepository categoryRepository, FavoriteRepository favoriteRepository,
            UserSettingRepository settingRepository) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.categoryRepository = categoryRepository;
        this.favoriteRepository = favoriteRepository;
        this.settingRepository = settingRepository;
    }

    @Override
    public AdminDashboardResponse getAdminDashboard() {
        AdminDashboardResponse dto = new AdminDashboardResponse();
        dto.setTotalUsers(userRepository.count());
        dto.setActiveUsers(userRepository.countByStatus(UserStatus.ACTIVE));
        dto.setInactiveUsers(userRepository.countByStatus(UserStatus.INACTIVE));
        dto.setTotalContacts(contactRepository.count());
        dto.setTotalCategories(categoryRepository.count());
        dto.setRecentlyRegisteredUsers(userRepository.findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("createdAt").descending()))
                .map(u -> new RecentUserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getStatus().name(), u.getCreatedAt()))
                .getContent());
        dto.setRecentlyCreatedContacts(contactRepository.findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("createdAt").descending()))
                .map(c -> new RecentContactResponse(c.getId(), c.getFullName(), c.getUser().getFullName(), c.getCreatedAt()))
                .getContent());
        return dto;
    }

    @Override
    public UserDashboardResponse getUserDashboard(String email) {
        User user = currentUser(email);
        int days = settingRepository.findByUserId(user.getId()).map(s -> s.getReminderDaysBefore()).orElse(7);

        UserDashboardResponse dto = new UserDashboardResponse();
        dto.setMyTotalContacts(contactRepository.countByUserId(user.getId()));
        dto.setMyTotalFavorites(favoriteRepository.countByUserId(user.getId()));
        dto.setMyTotalCategories(categoryRepository.countByUserId(user.getId()));
        dto.setRecentlyAddedContacts(contactRepository.findByUserId(user.getId(), PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("createdAt").descending()))
                .map(c -> new MyRecentContactResponse(c.getId(), c.getFullName(), c.getPhone(), c.getCreatedAt()))
                .getContent());
        dto.setUpcomingBirthdays(calculateUpcomingBirthdays(contactRepository.findByUserIdAndBirthdayIsNotNull(user.getId()), days));
        return dto;
    }

    @Override
    public List<UpcomingBirthdayResponse> getUpcomingBirthdays(String email, Integer days) {
        User user = currentUser(email);
        int daysAhead = days != null ? Math.max(0, days) : settingRepository.findByUserId(user.getId()).map(s -> s.getReminderDaysBefore()).orElse(7);
        return calculateUpcomingBirthdays(contactRepository.findByUserIdAndBirthdayIsNotNull(user.getId()), daysAhead);
    }

    @Override
    public List<UpcomingBirthdayResponse> getTodayBirthdays(String email) {
        User user = currentUser(email);
        LocalDate today = LocalDate.now();
        return contactRepository.findByUserIdAndBirthdayIsNotNull(user.getId()).stream()
                .filter(c -> isBirthdayToday(c.getBirthday(), today))
                .map(c -> new UpcomingBirthdayResponse(c.getId(), c.getFullName(), c.getBirthday(), today, 0))
                .sorted(Comparator.comparing(UpcomingBirthdayResponse::getFullName))
                .toList();
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private boolean isBirthdayToday(LocalDate birthday, LocalDate today) {
        if (birthday.getMonthValue() == 2 && birthday.getDayOfMonth() == 29 && !java.time.Year.isLeap(today.getYear())) {
            return today.getMonthValue() == 2 && today.getDayOfMonth() == 28;
        }
        return birthday.getMonthValue() == today.getMonthValue() && birthday.getDayOfMonth() == today.getDayOfMonth();
    }

    private List<UpcomingBirthdayResponse> calculateUpcomingBirthdays(List<Contact> contacts, int daysAhead) {
        LocalDate today = LocalDate.now();
        return contacts.stream().map(c -> {
            LocalDate next = nextBirthday(c.getBirthday(), today);
            long until = ChronoUnit.DAYS.between(today, next);
            return new UpcomingBirthdayResponse(c.getId(), c.getFullName(), c.getBirthday(), next, until);
        }).filter(b -> b.getDaysUntil() >= 0 && b.getDaysUntil() <= daysAhead)
          .sorted(Comparator.comparingLong(UpcomingBirthdayResponse::getDaysUntil).thenComparing(UpcomingBirthdayResponse::getFullName))
          .toList();
    }

    private LocalDate nextBirthday(LocalDate birthday, LocalDate today) {
        int month = birthday.getMonthValue();
        int day = birthday.getDayOfMonth();
        LocalDate candidate = safeDate(today.getYear(), month, day);
        if (candidate.isBefore(today)) candidate = safeDate(today.getYear() + 1, month, day);
        return candidate;
    }

    private LocalDate safeDate(int year, int month, int day) {
        if (month == 2 && day == 29 && !java.time.Year.isLeap(year)) return LocalDate.of(year, 2, 28);
        return LocalDate.of(year, month, day);
    }
}

