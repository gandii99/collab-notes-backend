package com.example.collabnotes.controller;

import com.example.collabnotes.dto.CreateUserTagRequest;
import com.example.collabnotes.dto.UserTagResponse;
import com.example.collabnotes.service.UserTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-tags")
@RequiredArgsConstructor
public class UserTagController {
    private final UserTagService userTagService;

    @GetMapping
    public List<UserTagResponse> getAllUserTags() {
        return userTagService.getAllUserTags();
    }

    @PostMapping
    public UserTagResponse createUserTag(@RequestBody CreateUserTagRequest createUserTagRequest) {
        return userTagService.createUserTag(createUserTagRequest);
    }

    @DeleteMapping("/{UserTagId}/delete-share/{userId}")
    public void deleteUserTagShare(@PathVariable Long userTagId, @PathVariable Long userId) {
        userTagService.deleteUserTagShare(userTagId);
    }
}
