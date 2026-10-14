package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inquiry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String answer;
    private boolean isAnswered;

    public Inquiry(String title, String content, User user) {
        this.title = title;
        this.content = content;
        this.user = user;
        this.isAnswered = false;
    }

    public void addAnswer(String answer) {
        this.answer = answer;
        this.isAnswered = true;
    }
}