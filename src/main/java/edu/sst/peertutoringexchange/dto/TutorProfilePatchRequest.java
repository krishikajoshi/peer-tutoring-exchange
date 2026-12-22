package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request body for partially updating a tutor profile (PATCH).
 * Only supplied (non-null) fields are changed; a field sent as null or
 * left out keeps its current value. A supplied blank value is invalid.
 */
public class TutorProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "email must not be blank")
    @Email(message = "email must be a valid email address")
    private String email;

    @Pattern(regexp = ".*\\S.*", message = "bio must not be blank")
    private String bio;

    @Size(min = 1, message = "subjectTags must not be empty")
    private List<@NotBlank(message = "subject tags must not be blank") String> subjectTags;

    public TutorProfilePatchRequest() {
    }

    public TutorProfilePatchRequest(String name, String email, String bio, List<String> subjectTags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.subjectTags = subjectTags;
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

    public List<@NotBlank(message = "subject tags must not be blank") String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<@NotBlank(message = "subject tags must not be blank") String> subjectTags) {
        this.subjectTags = subjectTags;
    }

}
