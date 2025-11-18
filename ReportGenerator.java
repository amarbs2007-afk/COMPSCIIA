package efapp.service;

import efapp.model.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportGenerator {

    public static void generateReport(StudentProfile student, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("Executive Function Assessment Report\n");
            writer.write("Student: " + student.getName() + "\n\n");

            if (student.getAssessments().isEmpty()) {
                writer.write("No assessments recorded.\n");
                return;
            }

            AssessmentRecord latest = student.getAssessments()
                    .get(student.getAssessments().size() - 1);

            writer.write("Date: " + latest.getTimestamp() + "\n\n");
            writer.write("Scores (1–5):\n");
            for (ExecutiveSkill skill : latest.getSkillScores().keySet()) {
                writer.write("  " + skill.name() + ": "
                        + latest.getSkillScores().get(skill) + "\n");
            }
        }
    }
}
