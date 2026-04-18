package org.example.miniblog.dao.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "articles")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
public class Article extends Post {

    // Articles have a summary/excerpt
    private String summary;


    public Article(Long id, String title, String content, java.time.LocalDateTime createdAt,
                   User author, String summary) {
        super(id, title, content, createdAt, author);
        this.summary = summary;
    }
}