package com.example.collabnotes.repository;

import com.example.collabnotes.entity.UserTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTagRepository extends JpaRepository<UserTag, Long> {
    List<UserTag> findAllByUserId(Long userId);

    Optional<UserTag> findByIdAndUserId(Long tagId, Long userId);
}
