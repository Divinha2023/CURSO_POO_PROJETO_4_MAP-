package module4;

import de.fhpotsdam.unfolding.data.PointFeature;
import processing.core.PGraphics;

public class OceanQuakeMarker extends EarthquakeMarker {

    public OceanQuakeMarker(PointFeature feature) {
        super(feature);
        isOnLand = false;
    }

    @Override
    protected void drawEarthquake(PGraphics pg, float x, float y) {
        pg.rect(x - radius, y - radius, radius * 2, radius * 2);
    }
}
