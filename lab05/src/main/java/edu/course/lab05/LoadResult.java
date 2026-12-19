package edu.course.lab05;

import java.util.List;

public final class LoadResult {
    private final List<TaskProfile> profiles;
    private final List<ValidationError> errors;

    public LoadResult(List<TaskProfile> profiles, List<ValidationError> errors) {
        this.profiles = List.copyOf(profiles);
        this.errors = List.copyOf(errors);
    }

    public List<TaskProfile> getProfiles() {
        return profiles;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }
}
