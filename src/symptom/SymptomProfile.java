package symptom;

import java.util.List;

public class SymptomProfile {

    private List<Object> conditions;
    private int severityWeight;
    private double riskMultiplier;
    private List<Object> environmentAmplifiers;

    public SymptomProfile(List<Object> conditions,
                          int severityWeight,
                          double riskMultiplier,
                          List<Object> environmentAmplifiers) {
        this.conditions = conditions;
        this.severityWeight = severityWeight;
        this.riskMultiplier = riskMultiplier;
        this.environmentAmplifiers = environmentAmplifiers;
    }

    public List<Object> getConditions() {
        return conditions;
    }

    public int getSeverityWeight() {
        return severityWeight;
    }

    public double getRiskMultiplier() {
        return riskMultiplier;
    }

    public List<Object> getEnvironmentAmplifiers() {
        return environmentAmplifiers;
    }
}
