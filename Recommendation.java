package efapp.model;

public class Recommendation {
    private final ExecutiveSkill skill;
    private final String strategy1;
    private final String strategy2;

    public Recommendation(ExecutiveSkill skill, String strategy1, String strategy2) {
        this.skill = skill;
        this.strategy1 = strategy1;
        this.strategy2 = strategy2;
    }

    public ExecutiveSkill getSkill() {
        return skill;
    }

    public String getStrategy1() {
        return strategy1;
    }

    public String getStrategy2() {
        return strategy2;
    }
}
