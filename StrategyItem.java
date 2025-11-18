package efapp.model;

import java.io.Serializable;

public class StrategyItem implements Serializable {
    private final ExecutiveSkill skill;
    private final int minScore;
    private final int maxScore;
    private final String description;

    public StrategyItem(ExecutiveSkill skill, int minScore, int maxScore, String description) {
        this.skill = skill;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.description = description;
    }

    public ExecutiveSkill getSkill() {
        return skill;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public String getDescription() {
        return description;
    }

    public boolean matchesScore(int score) {
        return score >= minScore && score <= maxScore;
    }
}
