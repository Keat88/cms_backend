package com.connectly.modules.dashboard.dto.response;

import java.util.List;

public class UserDashboardResponse {
    private long myTotalContacts;
    private long myTotalFavorites;
    private long myTotalCategories;
    private List<UpcomingBirthdayResponse> upcomingBirthdays;
    private List<MyRecentContactResponse> recentlyAddedContacts;

    public long getMyTotalContacts() { return myTotalContacts; }
    public void setMyTotalContacts(long myTotalContacts) { this.myTotalContacts = myTotalContacts; }
    public long getMyTotalFavorites() { return myTotalFavorites; }
    public void setMyTotalFavorites(long myTotalFavorites) { this.myTotalFavorites = myTotalFavorites; }
    public long getMyTotalCategories() { return myTotalCategories; }
    public void setMyTotalCategories(long myTotalCategories) { this.myTotalCategories = myTotalCategories; }
    public List<UpcomingBirthdayResponse> getUpcomingBirthdays() { return upcomingBirthdays; }
    public void setUpcomingBirthdays(List<UpcomingBirthdayResponse> upcomingBirthdays) { this.upcomingBirthdays = upcomingBirthdays; }
    public List<MyRecentContactResponse> getRecentlyAddedContacts() { return recentlyAddedContacts; }
    public void setRecentlyAddedContacts(List<MyRecentContactResponse> recentlyAddedContacts) { this.recentlyAddedContacts = recentlyAddedContacts; }
}
