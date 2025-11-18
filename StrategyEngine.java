package efapp.service;

import efapp.model.*;

import java.util.ArrayList;
import java.util.List;

public class StrategyEngine {

    public static List<Recommendation> generateRecommendations(
            List<SkillScore> scores,
            List<StrategyItem> catalog) {

        List<Recommendation> result = new ArrayList<>();

        for (SkillScore skillScore : scores) {
            int score = skillScore.getScore();
            if (score <= 3) { // threshold for “needs support”
                ExecutiveSkill skill = skillScore.getSkill();
                List<String> strategies = new ArrayList<>();

                for (StrategyItem item : catalog) {
                    if (item.getSkill() == skill && item.matchesScore(score)) {
                        strategies.add(item.getDescription());
                    }
                }

                String s1 = strategies.size() > 0 ? strategies.get(0) : "";
                String s2 = strategies.size() > 1 ? strategies.get(1) : "";
                result.add(new Recommendation(skill, s1, s2));
            }
        }
        return result;
    }
}
