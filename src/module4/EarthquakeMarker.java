package module4;

import de.fhpotsdam.unfolding.data.PointFeature;
import de.fhpotsdam.unfolding.geo.Location;
import de.fhpotsdam.unfolding.marker.SimplePointMarker;
import processing.core.PGraphics;

public abstract class EarthquakeMarker extends SimplePointMarker {

    private static final double MILES_TO_KILOMETERS = 1.6;
    private static final int THRESHOLD_INTERMEDIATE = 70;
    private static final int THRESHOLD_DEEP = 300;

    protected boolean isOnLand;
    protected float radius;

    public EarthquakeMarker(PointFeature feature) {
        super(feature.getLocation(), feature.getProperties());
        radius = Math.max(4, 1.75f * getMagnitude());
    }

    @Override
    public void draw(PGraphics pg, float x, float y) {
        if (!isHidden()) {
            pg.pushStyle();
            colorDetermine(pg);
            pg.stroke(0);
            drawEarthquake(pg, x, y);

            String age = getPropertyAsString("age");
            if ("Past Hour".equals(age) || "Past Day".equals(age)) {
                drawRecentMarker(pg, x, y);
            }

            pg.popStyle();
        }
    }

    protected abstract void drawEarthquake(PGraphics pg, float x, float y);

    private void colorDetermine(PGraphics pg) {
        float depth = getDepth();

        if (depth < THRESHOLD_INTERMEDIATE) {
            pg.fill(255, 255, 0);
        } else if (depth < THRESHOLD_DEEP) {
            pg.fill(0, 0, 255);
        } else {
            pg.fill(255, 0, 0);
        }
    }

    private void drawRecentMarker(PGraphics pg, float x, float y) {
        pg.stroke(0);
        pg.strokeWeight(2);
        pg.line(x - radius, y - radius, x + radius, y + radius);
        pg.line(x - radius, y + radius, x + radius, y - radius);
    }

    public boolean isOnLand() {
        return isOnLand;
    }

    public double threatCircle() {
        double miles = 20 * Math.pow(1.8, 2 * getMagnitude() - 5);
        return miles * MILES_TO_KILOMETERS;
    }

    public float getMagnitude() {
        Object magnitude = getProperty("magnitude");

        if (magnitude instanceof Number) {
            return ((Number) magnitude).floatValue();
        }

        if (magnitude != null) {
            try {
                return Float.parseFloat(magnitude.toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        return 0;
    }

    public float getDepth() {
        Object depth = getProperty("depth");

        if (depth instanceof Number) {
            return ((Number) depth).floatValue();
        }

        if (depth != null) {
            try {
                return Float.parseFloat(depth.toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        return 0;
    }

    public String getTitle() {
        return getPropertyAsString("title");
    }

    public Location getLocation() {
        return location;
    }

    protected String getPropertyAsString(String propertyName) {
        Object value = getProperty(propertyName);
        return value == null ? "" : value.toString();
    }
}
