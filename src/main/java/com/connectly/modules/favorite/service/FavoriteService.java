package com.connectly.modules.favorite.service;

import java.util.List;

import com.connectly.modules.favorite.dto.response.FavoriteResponse;

public interface FavoriteService {
    FavoriteResponse addFavorite(String email, Long contactId);
    List<FavoriteResponse> getMyFavorites(String email);
    void removeFavorite(String email, Long contactId);
}
