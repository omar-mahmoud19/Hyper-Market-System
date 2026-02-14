package Marketing;

import java.util.ArrayList;

public class MarketingManager {

    private final ArrayList<MarketingCampaign> campaigns = new ArrayList<>();
    private final ArrayList<AdvertisingChannel> channels = new ArrayList<>();

    public void addCampaign(MarketingCampaign c) {
        campaigns.add(c);
    }

    public void addChannel(AdvertisingChannel a) {
        channels.add(a);
    }

    public ArrayList<MarketingCampaign> getCampaigns() {
        return campaigns;
    }

    public ArrayList<AdvertisingChannel> getChannels() {
        return channels;
    }
}
