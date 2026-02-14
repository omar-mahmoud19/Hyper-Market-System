package Marketing;

import java.util.ArrayList;

public class ProductReport {

    private final String title;
    private final ArrayList<String> lines;

    public ProductReport(String title, ArrayList<String> lines) {
        this.title = title;
        this.lines = lines;
    }

    public String getTitle() { return title; }
    public ArrayList<String> getLines() { return lines; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(title).append(" ===\n");
        for(String l: lines){
            sb.append(l).append("\n");
        }
        return sb.toString();
    }
}
