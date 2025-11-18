package efapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

public class AssessmentRecord implements Serializable {
    private final LocalDateTime timestamp;
    private final Map<ExecutiveSkill, Integer> skillScores;
    private final Map<String, Integer> answers;

    public AssessmentRecord(LocalDateTime timestamp,
                            Map<ExecutiveSkill, Integer> skillScores,
                            Map<String, Integer> answers) {
        this.timestamp = timestamp;
        this.skillScores = skillScores;
        this.answers = answers;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Map<ExecutiveSkill, Integer> getSkillScores() {
        return skillScores;
    }

    public Map<String, Integer> getAnswers() {
        return answers;
    }
}
