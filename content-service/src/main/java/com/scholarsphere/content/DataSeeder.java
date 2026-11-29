package com.scholarsphere.content;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final ContentRepository repo;
    public DataSeeder(ContentRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        add("Distributed Systems Fundamentals", "A. Tanenbaum", Content.Type.BOOK, "Intro to distributed computing.", "Chapter 1: What is a distributed system? ...");
        add("Journal of Applied AI - Vol 12", "Various", Content.Type.JOURNAL, "Peer-reviewed AI articles.", "Article 1: Transformers in production ...");
        add("Secure Microservice Patterns", "R. Verma", Content.Type.RESEARCH_PAPER, "Research on JWT and service meshes.", "Abstract: We study token-based protection ...");
    }

    private void add(String t, String a, Content.Type ty, String d, String b) {
        Content c = new Content();
        c.title = t; c.author = a; c.type = ty; c.description = d; c.body = b;
        repo.save(c);
    }
}
