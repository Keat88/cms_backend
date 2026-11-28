package com.connectly.modules.favorite.mapper;

import com.connectly.modules.contact.mapper.ContactMapper;
import com.connectly.modules.favorite.dto.response.FavoriteResponse;
import com.connectly.modules.favorite.entity.Favorite;

public final class FavoriteMapper {
    private FavoriteMapper() {}

    public static FavoriteResponse toResponse(Favorite favorite) {
        FavoriteResponse dto = new FavoriteResponse();
        dto.setId(favorite.getId());
        dto.setCreatedAt(favorite.getCreatedAt());
        dto.setContact(ContactMapper.toResponse(favorite.getContact()));
        return dto;
    }
}
