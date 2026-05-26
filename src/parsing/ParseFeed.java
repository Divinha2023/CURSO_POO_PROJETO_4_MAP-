package parsing;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.fhpotsdam.unfolding.data.PointFeature;
import de.fhpotsdam.unfolding.geo.Location;
import processing.core.PApplet;
import processing.data.XML;

public class ParseFeed {

    private static final Pattern MAGNITUDE_PATTERN = Pattern.compile("M\\s*([0-9]+\\.?[0-9]*)");

    private ParseFeed() {
    }

    public static List<PointFeature> parseEarthquake(PApplet applet, String source) {
        List<PointFeature> earthquakes = new ArrayList<PointFeature>();
        XML feed = applet.loadXML(source);

        if (feed == null) {
            return earthquakes;
        }

        for (XML entry : feed.getChildren("entry")) {
            PointFeature earthquake = parseEntry(entry);

            if (earthquake != null) {
                earthquakes.add(earthquake);
            }
        }

        return earthquakes;
    }

    private static PointFeature parseEntry(XML entry) {
        String point = childText(entry, "georss:point", "point");

        if (point == null) {
            return null;
        }

        String[] coordinates = point.trim().split("\\s+");

        if (coordinates.length < 2) {
            return null;
        }

        float latitude = parseFloat(coordinates[0], 0);
        float longitude = parseFloat(coordinates[1], 0);
        String title = childText(entry, "title");

        PointFeature feature = new PointFeature(new Location(latitude, longitude));
        feature.addProperty("title", title == null ? "Untitled earthquake" : title);
        feature.addProperty("magnitude", parseMagnitude(title));
        feature.addProperty("depth", parseDepth(childText(entry, "georss:elev", "elev")));
        feature.addProperty("age", parseAge(entry));

        return feature;
    }

    private static String childText(XML xml, String... names) {
        for (String name : names) {
            XML child = xml.getChild(name);

            if (child != null) {
                return child.getContent();
            }
        }

        return null;
    }

    private static float parseMagnitude(String title) {
        if (title == null) {
            return 0;
        }

        Matcher matcher = MAGNITUDE_PATTERN.matcher(title);

        if (matcher.find()) {
            return parseFloat(matcher.group(1), 0);
        }

        return 0;
    }

    private static float parseDepth(String elevationMeters) {
        float elevation = parseFloat(elevationMeters, 0);
        return Math.abs(elevation) / 1000;
    }

    private static String parseAge(XML entry) {
        for (XML category : entry.getChildren("category")) {
            String label = category.getString("label");
            String term = category.getString("term");

            if ("Age".equalsIgnoreCase(label) && term != null && term.length() > 0) {
                return term;
            }
        }

        String updated = childText(entry, "updated");
        if (updated == null || updated.length() == 0) {
            return "Past Week";
        }

        try {
            Duration age = Duration.between(Instant.parse(updated.trim()), Instant.now());

            if (age.toHours() <= 1) {
                return "Past Hour";
            }

            if (age.toHours() <= 24) {
                return "Past Day";
            }

            if (age.toDays() <= 7) {
                return "Past Week";
            }

            return "Past Month";
        } catch (DateTimeParseException e) {
            return "Past Week";
        }
    }

    private static float parseFloat(String value, float fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
