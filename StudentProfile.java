package efapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StudentProfile implements Serializable {
    private final String name;
    private final List<AssessmentRecord> assessments = new ArrayList<>();

    public StudentProfile(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<AssessmentRecord> getAssessments() {
        return assessments;
    }

    public void addAssessment(AssessmentRecord record) {
        assessments.add(record);
    }

    @Override
    public String toString() {
        return name;
    }
}
