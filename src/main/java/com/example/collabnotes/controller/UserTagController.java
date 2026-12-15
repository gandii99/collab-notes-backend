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
    public UserTagResponse createUserTag(@RequestBody CreateUserTagRequest request) {
        return userTagService.createUserTag(request);
    }

    @PatchMapping("/{tagId}")
    public UserTagResponse updateUserTag(@PathVariable Long tagId, @RequestBody CreateUserTagRequest request) {
        return userTagService.updateUserTag(tagId, request);
    }


    @DeleteMapping("/{tagId}/delete")
    public void deleteUserTag(@PathVariable Long tagId) {
        userTagService.deleteUserTag(tagId);
    }
}
