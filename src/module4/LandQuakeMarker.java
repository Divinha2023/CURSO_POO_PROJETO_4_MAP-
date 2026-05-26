package module4;

import de.fhpotsdam.unfolding.data.PointFeature;
import processing.core.PGraphics;

public class LandQuakeMarker extends EarthquakeMarker {

    public LandQuakeMarker(PointFeature feature) {
        super(feature);
        isOnLand = true;
    }

    @Override
    protected void drawEarthquake(PGraphics pg, float x, float y) {
        pg.ellipse(x, y, radius * 2, radius * 2);
    }
}
