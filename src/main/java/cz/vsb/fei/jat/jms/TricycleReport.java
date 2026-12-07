package cz.vsb.fei.jat.jms;

public record TricycleReport(long childId, String color, double wheelDiameter) {

    public static final String TYPE = "REPORT";

    public String toText() {
        return TYPE + ";childId=" + childId + ";color=" + color + ";wheelDiameter=" + wheelDiameter;
    }

    public static TricycleReport parse(String text) {
        String[] parts = text.split(";");
        if (parts.length != 4 || !TYPE.equals(parts[0])) {
            throw new IllegalArgumentException("Invalid report message: " + text);
        }
        long childId = Long.parseLong(value(parts[1], "childId"));
        String color = value(parts[2], "color");
        double wheelDiameter = Double.parseDouble(value(parts[3], "wheelDiameter"));
        return new TricycleReport(childId, color, wheelDiameter);
    }

    private static String value(String part, String key) {
        int idx = part.indexOf('=');
        if (idx < 0 || !part.substring(0, idx).equals(key)) {
            throw new IllegalArgumentException("Missing key '" + key + "' in '" + part + "'");
        }
        return part.substring(idx + 1);
    }
}
