package com.example.collabnotes.mapper;

import com.example.collabnotes.dto.UserTagResponse;
import com.example.collabnotes.entity.UserTag;
import org.springframework.stereotype.Component;

@Component
public class UserTagResponseMapper {

    public UserTagResponse map(UserTag userTag) {

        if (userTag == null) {
            return null;
        }

        return UserTagResponse.builder()
                .id(userTag.getId())
                .name(userTag.getName())
                .textColor(userTag.getTextColor())
                .backgroundColor(userTag.getBackgroundColor())
                .build();
    }


}
