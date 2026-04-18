package org.example.miniblog.dao.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "video_posts")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
public class VideoPost extends Post {

    private String videoUrl;

    public VideoPost(Long id, String title, String content, java.time.LocalDateTime createdAt,
                     User author, String videoUrl) {
        super(id, title, content, createdAt, author);
        this.videoUrl = videoUrl;
    }
}