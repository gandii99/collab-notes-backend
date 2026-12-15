package com.example.collabnotes.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_tags",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "user_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 7)
    private String textColor;

    @Column(nullable = false, length = 7)
    private String backgroundColor;
}
