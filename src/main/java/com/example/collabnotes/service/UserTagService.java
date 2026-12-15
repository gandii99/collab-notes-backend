package com.example.collabnotes.service;

import com.example.collabnotes.dto.CreateUserTagRequest;
import com.example.collabnotes.dto.UserTagResponse;
import com.example.collabnotes.entity.User;
import com.example.collabnotes.entity.UserTag;
import com.example.collabnotes.mapper.CreateUserTagRequestMapper;
import com.example.collabnotes.mapper.UserTagResponseMapper;
import com.example.collabnotes.repository.UserRepository;
import com.example.collabnotes.repository.UserTagRepository;
import com.example.collabnotes.security.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserTagService {

    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;
    private final UserTagRepository userTagRepository;
    private final CreateUserTagRequestMapper createUserTagRequestMapper;
    private final UserTagResponseMapper userTagResponseMapper;

    public UserTagResponse createUserTag(CreateUserTagRequest createUserTagRequest) {
        Long userId = currentUserProvider.requireUserId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        UserTag userTagToCreate = createUserTagRequestMapper.map(createUserTagRequest);
        userTagToCreate.setUser(user);
        UserTag userTagCreated = userTagRepository.save(userTagToCreate);
        return userTagResponseMapper.map(userTagCreated);
    }

    @Transactional
    public UserTagResponse updateUserTag(Long tagId, CreateUserTagRequest request) {
        Long userId = currentUserProvider.requireUserId();

        UserTag userTag = userTagRepository.findById(tagId)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found"));

        if (!userTag.getUser()
                .getId()
                .equals(userId)) {
            throw new AccessDeniedException("You cannot edit this tag");
        }

        userTag.setName(request.getName());
        userTag.setTextColor(request.getTextColor());
        userTag.setBackgroundColor(request.getBackgroundColor());

        UserTag updatedTag = userTagRepository.save(userTag);

        return userTagResponseMapper.map(updatedTag);
    }

    public List<UserTagResponse> getAllUserTags() {

        Long userId = currentUserProvider.requireUserId();

        List<UserTag> userTags = userTagRepository.findAllByUserId(userId);
        return userTags.stream()
                .map(userTagResponseMapper::map)
                .toList();
    }

    public void deleteUserTag(Long userTagId) {
        Long userId = currentUserProvider.requireUserId();

        UserTag userTag = userTagRepository.findById(userTagId)
                .orElseThrow(() -> new EntityNotFoundException("User tag not found"));

        if (!userTag.getUser()
                .getId()
                .equals(userId)) {
            throw new AccessDeniedException("You do not have permission to delete this user tag");
        }

        userTagRepository.delete(userTag);
    }
}



