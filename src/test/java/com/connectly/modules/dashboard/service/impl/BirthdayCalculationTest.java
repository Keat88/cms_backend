package com.connectly.modules.dashboard.service.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class BirthdayCalculationTest {

    @Test
    void feb29BecomesFeb28OnNonLeapYear() {
        DashboardServiceImpl svc = new DashboardServiceImpl(null, null, null, null, null);
        LocalDate today = LocalDate.of(2025, 3, 1);
        var next = invokeNextBirthday(svc, LocalDate.of(2000, 2, 29), today);
        assertEquals(LocalDate.of(2026, 2, 28), next);
    }

    @Test
    void birthdayNextYearWhenPassed() {
        DashboardServiceImpl svc = new DashboardServiceImpl(null, null, null, null, null);
        LocalDate today = LocalDate.of(2026, 12, 1);
        var next = invokeNextBirthday(svc, LocalDate.of(1990, 1, 10), today);
        assertEquals(LocalDate.of(2027, 1, 10), next);
    }

    private LocalDate invokeNextBirthday(DashboardServiceImpl svc, LocalDate birthday, LocalDate today) {
        try {
            var m = DashboardServiceImpl.class.getDeclaredMethod("nextBirthday", LocalDate.class, LocalDate.class);
            m.setAccessible(true);
            return (LocalDate) m.invoke(svc, birthday, today);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
