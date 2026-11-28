package com.connectly.modules.dashboard.dto.response;

import java.util.List;

public class AdminDashboardResponse {
    private long totalUsers;
    private long activeUsers;
    private long inactiveUsers;
    private long totalContacts;
    private long totalCategories;
    private List<RecentUserResponse> recentlyRegisteredUsers;
    private List<RecentContactResponse> recentlyCreatedContacts;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getActiveUsers() { return activeUsers; }
    public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
    public long getInactiveUsers() { return inactiveUsers; }
    public void setInactiveUsers(long inactiveUsers) { this.inactiveUsers = inactiveUsers; }
    public long getTotalContacts() { return totalContacts; }
    public void setTotalContacts(long totalContacts) { this.totalContacts = totalContacts; }
    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }
    public List<RecentUserResponse> getRecentlyRegisteredUsers() { return recentlyRegisteredUsers; }
    public void setRecentlyRegisteredUsers(List<RecentUserResponse> recentlyRegisteredUsers) { this.recentlyRegisteredUsers = recentlyRegisteredUsers; }
    public List<RecentContactResponse> getRecentlyCreatedContacts() { return recentlyCreatedContacts; }
    public void setRecentlyCreatedContacts(List<RecentContactResponse> recentlyCreatedContacts) { this.recentlyCreatedContacts = recentlyCreatedContacts; }
}
