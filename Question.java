package efapp.model;

import java.io.Serializable;
import java.util.List;

public class Question implements Serializable {
    private final String id;
    private final ExecutiveSkill skill;
    private final String text;
    private final List<String> options;
    private final List<Integer> scores;

    public Question(String id,
                    ExecutiveSkill skill,
                    String text,
                    List<String> options,
                    List<Integer> scores) {
        this.id = id;
        this.skill = skill;
        this.text = text;
        this.options = options;
        this.scores = scores;
    }

    public String getId() {
        return id;
    }

    public ExecutiveSkill getSkill() {
        return skill;
    }

    public String getText() {
        return text;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getScoreForOptionIndex(int index) {
        return scores.get(index);
    }
}
