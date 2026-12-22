package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A tutor in the directory. One tutor can publish many tutoring offers.
 */
@Entity
@Table(name = "tutor_profiles")
public class TutorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 1000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "tutor_profile_subject_tags",
            joinColumns = @JoinColumn(name = "tutor_profile_id"))
    @Column(name = "subject_tag", nullable = false)
    private Set<String> subjectTags = new LinkedHashSet<>();

    public TutorProfile() {
    }

    public TutorProfile(String name, String email, String bio, Set<String> subjectTags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.subjectTags = subjectTags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(Set<String> subjectTags) {
        this.subjectTags = subjectTags;
    }
}
