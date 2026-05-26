package module4;

import de.fhpotsdam.unfolding.data.Feature;
import de.fhpotsdam.unfolding.data.PointFeature;
import de.fhpotsdam.unfolding.marker.SimplePointMarker;
import processing.core.PGraphics;

public class CityMarker extends SimplePointMarker {

    public static final int TRI_SIZE = 5;

    public CityMarker(Feature city) {
        super(((PointFeature) city).getLocation(), city.getProperties());
    }

    @Override
    public void draw(PGraphics pg, float x, float y) {
        if (!isHidden()) {
            pg.pushStyle();
            pg.fill(150, 30, 30);
            pg.stroke(0);
            pg.triangle(x, y - TRI_SIZE, x - TRI_SIZE, y + TRI_SIZE,
                    x + TRI_SIZE, y + TRI_SIZE);
            pg.popStyle();
        }
    }
}
