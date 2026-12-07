package cz.vsb.fei.jat.jms;

public record TricycleRequest(long childId, String color) {

    public static final String TYPE = "REQUEST";

    public String toText() {
        return TYPE + ";childId=" + childId + ";color=" + color;
    }

    public static TricycleRequest parse(String text) {
        String[] parts = text.split(";");
        if (parts.length != 3 || !TYPE.equals(parts[0])) {
            throw new IllegalArgumentException("Invalid request message: " + text);
        }
        long childId = Long.parseLong(value(parts[1], "childId"));
        String color = value(parts[2], "color");
        return new TricycleRequest(childId, color);
    }

    private static String value(String part, String key) {
        int idx = part.indexOf('=');
        if (idx < 0 || !part.substring(0, idx).equals(key)) {
            throw new IllegalArgumentException("Missing key '" + key + "' in '" + part + "'");
        }
        return part.substring(idx + 1);
    }
}
