package Marketing;

import java.util.Date;

public class MarketingCampaign {
    private final String id;
    private final String name;
    private double budget;
    private final String targetAudience;
    private final Date startDate;
    private final Date endDate;

    public MarketingCampaign(String id, String name, double budget, String targetAudience, Date startDate, Date endDate) {
        this.id = id;
        this.name = name;
        this.budget = budget;
        this.targetAudience = targetAudience;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getBudget() { return budget; }
    public String getTargetAudience() { return targetAudience; }
    public Date getStartDate() { return startDate; }
    public Date getEndDate() { return endDate; }

    public void setBudget(double budget) { this.budget = budget; }

    @Override
    public String toString() {
        return id + "," + name + "," + budget + "," + targetAudience + "," + startDate + "," + endDate;
    }
}

