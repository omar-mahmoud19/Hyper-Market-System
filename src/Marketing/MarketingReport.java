package Marketing;

public class MarketingReport {
    private final MarketingCampaign campaign;
    private final double cost;
    private final double revenue;
    private double roi;

    public MarketingReport(MarketingCampaign campaign, double cost, double revenue) {
        this.campaign = campaign;
        this.cost = cost;
        this.revenue = revenue;
        calculateROI();
    }

    private void calculateROI() {
        if (cost == 0) roi = 0;
        else roi = (revenue - cost) / cost * 100;
    }

    public double getROI() { return roi; }
    public MarketingCampaign getCampaign() { return campaign; }

    @Override
    public String toString() {
        return "Campaign: " + campaign.getName() + " | ROI: " + roi + "%";
    }
}
