package efapp.model;

public class SkillScore {
    private final ExecutiveSkill skill;
    private final int score; // 1–5

    public SkillScore(ExecutiveSkill skill, int score) {
        this.skill = skill;
        this.score = score;
    }

    public ExecutiveSkill getSkill() {
        return skill;
    }

    public int getScore() {
        return score;
    }
}
