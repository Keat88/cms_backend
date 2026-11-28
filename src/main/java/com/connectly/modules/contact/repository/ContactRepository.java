package com.connectly.modules.contact.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.connectly.modules.contact.entity.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    Optional<Contact> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
    Page<Contact> findByUserId(Long userId, Pageable pageable);
    java.util.List<Contact> findByUserIdAndBirthdayIsNotNull(Long userId);

    @Query("SELECT DISTINCT c FROM Contact c LEFT JOIN c.categories cat WHERE c.user.id = :userId " +
            "AND (:categoryId IS NULL OR cat.id = :categoryId) " +
            "AND (:birthday IS NULL OR c.birthday = :birthday) " +
            "AND (:company IS NULL OR LOWER(c.company) LIKE LOWER(CONCAT('%', :company, '%')))")
    Page<Contact> findByUserWithFilters(@Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("birthday") LocalDate birthday,
            @Param("company") String company,
            Pageable pageable);

    @Query("SELECT DISTINCT c FROM Contact c LEFT JOIN c.categories cat WHERE " +
            "(:categoryId IS NULL OR cat.id = :categoryId) " +
            "AND (:birthday IS NULL OR c.birthday = :birthday) " +
            "AND (:company IS NULL OR LOWER(c.company) LIKE LOWER(CONCAT('%', :company, '%')))")
    Page<Contact> findAllWithFilters(@Param("categoryId") Long categoryId,
            @Param("birthday") LocalDate birthday,
            @Param("company") String company,
            Pageable pageable);

    @Query("SELECT DISTINCT c FROM Contact c WHERE c.user.id = :userId AND (" +
            "(:name IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:phone IS NULL OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :phone, '%'))) AND " +
            "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:company IS NULL OR LOWER(c.company) LIKE LOWER(CONCAT('%', :company, '%'))))")
    Page<Contact> searchByUser(@Param("userId") Long userId,
            @Param("name") String name,
            @Param("phone") String phone,
            @Param("email") String email,
            @Param("company") String company,
            Pageable pageable);

    @Query("SELECT DISTINCT c FROM Contact c WHERE " +
            "(:name IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:phone IS NULL OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :phone, '%'))) AND " +
            "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:company IS NULL OR LOWER(c.company) LIKE LOWER(CONCAT('%', :company, '%')))")
    Page<Contact> searchAll(@Param("name") String name,
            @Param("phone") String phone,
            @Param("email") String email,
            @Param("company") String company,
            Pageable pageable);
}

