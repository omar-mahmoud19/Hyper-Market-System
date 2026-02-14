package Inventory;

import java.io.*;
import java.util.*;

public class DamageReportManager {

    private static final String FILE_NAME = "src/data/damagedItems.txt";

    private final List<DamageReport> reports = new ArrayList<>();

    public DamageReportManager() {
        loadReports();
    }

    private void loadReports() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 4) {
                    DamageReport report = new DamageReport(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            parts[3]
                    );
                    reports.add(report);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading damage reports: " + e.getMessage());
        }
    }

    private void saveReports() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (DamageReport r : reports) {
                bw.write(r.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reports: " + e.getMessage());
        }
    }

    public void addReport(DamageReport report) {
        reports.add(report);
        saveReports();
        System.out.println("Damage report added.");
    }

    public List<DamageReport> getAllReports() {
        return reports;
    }

    public List<DamageReport> searchReportsByProductID(int productID) {

        List<DamageReport> result = new ArrayList<>();

        for (DamageReport r : reports) {
            if (r.getProductID() == productID) {
                result.add(r);
            }
        }

        return result;
    }

    public boolean deleteReport(int productID, String date) {

        Iterator<DamageReport> it = reports.iterator();
        boolean found = false;

        while (it.hasNext()) {
            DamageReport r = it.next();
            if (r.getProductID() == productID && r.getDate().equals(date)) {
                it.remove();
                found = true;
                break;
            }
        }

        if (found) {
            saveReports();
            System.out.println("Damage report deleted.");
        } else {
            System.out.println("Report not found.");
        }

        return found;
    }
}