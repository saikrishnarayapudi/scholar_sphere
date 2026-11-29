package com.scholarsphere.content;

import jakarta.persistence.*;

@Entity
@Table(name = "contents")
public class Content {
    public enum Type { BOOK, JOURNAL, RESEARCH_PAPER }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String title;
    @Column(nullable = false)
    public String author;
    @Enumerated(EnumType.STRING)
    public Type type;
    @Column(length = 2000)
    public String description;
    @Column(length = 20000, nullable = false)
    public String body;
}
