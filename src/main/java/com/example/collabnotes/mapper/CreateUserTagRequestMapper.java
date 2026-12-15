package com.example.collabnotes.mapper;

import com.example.collabnotes.dto.CreateUserTagRequest;
import com.example.collabnotes.entity.UserTag;
import org.springframework.stereotype.Component;

@Component
public class CreateUserTagRequestMapper {
    public UserTag map(CreateUserTagRequest request) {
        if (request == null) {
            return null;
        }

        return UserTag.builder()
                .name(request.getName())
                .backgroundColor(request.getBackgroundColor())
                .textColor(request.getTextColor())
                .build();
    }
}
