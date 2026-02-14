package Marketing;

import Utils.FileManager;

public class ReportManager {

    private final String path = "reports.txt";

    public void saveReport(ProductReport report) {
        FileManager.appendToFile(path, "=== " + report.getTitle() + " ===");
        for (String l : report.getLines()) {
            FileManager.appendToFile(path, l);
        }
        FileManager.appendToFile(path, "-----------------------");
    }
}
