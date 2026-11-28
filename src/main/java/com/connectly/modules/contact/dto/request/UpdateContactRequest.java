package com.connectly.modules.contact.dto.request;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateContactRequest {
    @NotBlank(message = "Full name is required")
    @Size(max = 150)
    private String fullName;
    @Size(max = 30)
    private String phone;
    @Email(message = "Email must be valid")
    @Size(max = 255)
    private String email;
    @Size(max = 500)
    private String address;
    private LocalDate birthday;
    @Size(max = 150)
    private String company;
    @Size(max = 500)
    private String photo;
    private String description;
    private Set<Long> categoryIds;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<Long> getCategoryIds() { return categoryIds; }
    public void setCategoryIds(Set<Long> categoryIds) { this.categoryIds = categoryIds; }
}
