package module4;

import java.util.ArrayList;
import java.util.List;

import de.fhpotsdam.unfolding.UnfoldingMap;
import de.fhpotsdam.unfolding.core.Coordinate;
import de.fhpotsdam.unfolding.data.Feature;
import de.fhpotsdam.unfolding.data.GeoJSONReader;
import de.fhpotsdam.unfolding.data.PointFeature;
import de.fhpotsdam.unfolding.geo.Location;
import de.fhpotsdam.unfolding.marker.AbstractShapeMarker;
import de.fhpotsdam.unfolding.marker.Marker;
import de.fhpotsdam.unfolding.marker.MultiMarker;
import de.fhpotsdam.unfolding.providers.OpenStreetMap;
import de.fhpotsdam.unfolding.utils.MapUtils;
import parsing.ParseFeed;
import processing.core.PApplet;

public class EarthquakeCityMap extends PApplet {

    private static final long serialVersionUID = 1L;

    private static final boolean OFFLINE = true;

    private static final String EARTHQUAKE_URL =
            "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/2.5_week.atom";
    private static final String EARTHQUAKE_FILE = "data/earthquakes.atom";
    private static final String CITY_FILE = "data/city-data.json";
    private static final String COUNTRY_FILE = "data/countries.geo.json";

    private static final int WINDOW_WIDTH = 950;
    private static final int WINDOW_HEIGHT = 650;
    private static final int INITIAL_ZOOM_LEVEL = 2;
    private static final int MIN_ZOOM_LEVEL = 2;
    private static final int MAX_ZOOM_LEVEL = 6;
    private static final Location INITIAL_LOCATION = new Location(20, 0);
    private static final float MAP_MIN_LATITUDE = -84;
    private static final float MAP_MAX_LATITUDE = 84;
    private static final float MAP_MIN_LONGITUDE = -180;
    private static final float MAP_MAX_LONGITUDE = 180;

    private static final int LEGEND_X = 25;
    private static final int LEGEND_Y = 50;
    private static final int LEGEND_WIDTH = 160;
    private static final int LEGEND_HEIGHT = 330;
    private static final int LEGEND_SYMBOL_X = LEGEND_X + 27;
    private static final int LEGEND_TEXT_X = LEGEND_X + 53;
    private static final boolean SAVE_DEMO_FRAME =
            Boolean.getBoolean("module4.saveDemoFrame");
    private static final int DEMO_FRAME_NUMBER = 180;
    private static final String DEMO_FRAME_FILE = "docs/project-demo.png";

    private UnfoldingMap map;
    private List<Marker> countryMarkers;
    private List<Marker> cityMarkers;
    private List<Marker> quakeMarkers;
    private boolean demoFrameSaved;

    public void setup() {
        size(WINDOW_WIDTH, WINDOW_HEIGHT);

        initializeMap();

        String earthquakeSource = OFFLINE ? EARTHQUAKE_FILE : EARTHQUAKE_URL;

        // Descomente uma linha por vez para testar printQuakes().
        // earthquakeSource = "data/test1.atom";
        // earthquakeSource = "data/test2.atom";

        loadMarkers(earthquakeSource);
        map.addMarkers(quakeMarkers);
        map.addMarkers(cityMarkers);

        printQuakes();
    }

    public void draw() {
        background(10);
        keepMapInsideBounds();
        map.draw();
        addLegend();
        saveDemoFrameIfRequested();
    }

    public void mouseDragged() {
        keepMapInsideBounds();
    }

    public void mouseReleased() {
        keepMapInsideBounds();
    }

    private void initializeMap() {
        map = new UnfoldingMap(this, 0, 0, width, height, new CartoLightMapProvider());
        map.setZoomRange(MIN_ZOOM_LEVEL, MAX_ZOOM_LEVEL);
        map.zoomAndPanTo(INITIAL_LOCATION, INITIAL_ZOOM_LEVEL);
        map.setTweening(true);
        map.setBackgroundColor(color(220, 228, 230));
        MapUtils.createDefaultEventDispatcher(this, map);
    }

    private void loadMarkers(String earthquakeSource) {
        countryMarkers = MapUtils.createSimpleMarkers(
                GeoJSONReader.loadData(this, COUNTRY_FILE));

        cityMarkers = new ArrayList<Marker>();
        for (Feature city : GeoJSONReader.loadData(this, CITY_FILE)) {
            cityMarkers.add(new CityMarker(city));
        }

        quakeMarkers = new ArrayList<Marker>();
        for (PointFeature earthquake : ParseFeed.parseEarthquake(this, earthquakeSource)) {
            if (isLand(earthquake)) {
                quakeMarkers.add(new LandQuakeMarker(earthquake));
            } else {
                quakeMarkers.add(new OceanQuakeMarker(earthquake));
            }
        }
    }

    private boolean isLand(PointFeature earthquake) {
        for (Marker country : countryMarkers) {
            if (isInCountry(earthquake, country)) {
                return true;
            }
        }

        return false;
    }

    private boolean isInCountry(PointFeature earthquake, Marker country) {
        Location checkLocation = earthquake.getLocation();

        if (country instanceof MultiMarker) {
            for (Marker marker : ((MultiMarker) country).getMarkers()) {
                if (marker instanceof AbstractShapeMarker
                        && ((AbstractShapeMarker) marker).isInsideByLocation(checkLocation)) {
                    earthquake.addProperty("country", country.getProperty("name"));
                    return true;
                }
            }
        } else if (country instanceof AbstractShapeMarker
                && ((AbstractShapeMarker) country).isInsideByLocation(checkLocation)) {
            earthquake.addProperty("country", country.getProperty("name"));
            return true;
        }

        return false;
    }

    private void printQuakes() {
        int totalWaterQuakes = quakeMarkers.size();

        for (Marker country : countryMarkers) {
            String countryName = getPropertyAsString(country, "name");
            int countryQuakes = 0;

            for (Marker marker : quakeMarkers) {
                EarthquakeMarker earthquake = (EarthquakeMarker) marker;
                String earthquakeCountry = getPropertyAsString(earthquake, "country");

                if (earthquake.isOnLand() && countryName.equals(earthquakeCountry)) {
                    countryQuakes++;
                }
            }

            if (countryQuakes > 0) {
                System.out.println(countryName + ": " + countryQuakes);
                totalWaterQuakes -= countryQuakes;
            }
        }

        System.out.println("OCEAN QUAKES: " + totalWaterQuakes);
    }

    private String getPropertyAsString(Marker marker, String propertyName) {
        Object value = marker.getProperty(propertyName);
        return value == null ? "" : value.toString();
    }

    private void keepMapInsideBounds() {
        if (map == null) {
            return;
        }

        if (map.getZoomLevel() < MIN_ZOOM_LEVEL) {
            map.zoomToLevel(MIN_ZOOM_LEVEL);
        } else if (map.getZoomLevel() > MAX_ZOOM_LEVEL) {
            map.zoomToLevel(MAX_ZOOM_LEVEL);
        }

        Location center = map.getCenter();
        Location topLeft = map.getTopLeftBorder();
        Location bottomRight = map.getBottomRightBorder();

        float latitude = center.getLat();
        float longitude = center.getLon();

        if (topLeft.getLat() > MAP_MAX_LATITUDE) {
            latitude -= topLeft.getLat() - MAP_MAX_LATITUDE;
        }

        if (bottomRight.getLat() < MAP_MIN_LATITUDE) {
            latitude += MAP_MIN_LATITUDE - bottomRight.getLat();
        }

        if (topLeft.getLon() < MAP_MIN_LONGITUDE) {
            longitude += MAP_MIN_LONGITUDE - topLeft.getLon();
        }

        if (bottomRight.getLon() > MAP_MAX_LONGITUDE) {
            longitude -= bottomRight.getLon() - MAP_MAX_LONGITUDE;
        }

        latitude = constrain(latitude, MAP_MIN_LATITUDE, MAP_MAX_LATITUDE);
        longitude = constrain(longitude, MAP_MIN_LONGITUDE, MAP_MAX_LONGITUDE);

        if (latitude != center.getLat() || longitude != center.getLon()) {
            map.setTweening(false);
            map.panTo(new Location(latitude, longitude));
            map.setTweening(true);
        }
    }

    private void addLegend() {
        fill(255, 250, 240);
        stroke(150);
        rect(LEGEND_X, LEGEND_Y, LEGEND_WIDTH, LEGEND_HEIGHT);

        fill(0);
        textSize(12);
        text("Legenda do mapa", LEGEND_X + 15, LEGEND_Y + 25);

        drawCityLegendItem(LEGEND_Y + 60, "Cidade");
        drawLandQuakeLegendItem(LEGEND_Y + 95, "Terremoto em terra");
        drawOceanQuakeLegendItem(LEGEND_Y + 125, "Terremoto no mar");

        fill(0);
        text("Profundidade", LEGEND_X + 15, LEGEND_Y + 165);

        drawDepthLegendItem(LEGEND_Y + 187, color(255, 255, 0), "Raso");
        drawDepthLegendItem(LEGEND_Y + 212, color(0, 0, 255), "Intermediario");
        drawDepthLegendItem(LEGEND_Y + 237, color(255, 0, 0), "Profundo");
        drawRecentLegendItem(LEGEND_Y + 277, "Ultimo dia");

        fill(0);
        text("Use o mouse para mover", LEGEND_X + 15, LEGEND_Y + 312);
        text("o mapa e dar zoom.", LEGEND_X + 15, LEGEND_Y + 328);
    }

    private void drawCityLegendItem(int y, String label) {
        fill(150, 30, 30);
        stroke(0);
        triangle(LEGEND_SYMBOL_X, y - 8, LEGEND_SYMBOL_X - 5, y + 2,
                LEGEND_SYMBOL_X + 5, y + 2);
        fill(0);
        text(label, LEGEND_TEXT_X, y + 2);
    }

    private void drawLandQuakeLegendItem(int y, String label) {
        fill(255);
        stroke(0);
        ellipse(LEGEND_SYMBOL_X, y, 12, 12);
        fill(0);
        text(label, LEGEND_TEXT_X, y + 5);
    }

    private void drawOceanQuakeLegendItem(int y, String label) {
        fill(255);
        stroke(0);
        rect(LEGEND_SYMBOL_X - 6, y - 6, 12, 12);
        fill(0);
        text(label, LEGEND_TEXT_X, y + 5);
    }

    private void drawDepthLegendItem(int y, int markerColor, String label) {
        fill(markerColor);
        stroke(0);
        rect(LEGEND_SYMBOL_X - 7, y - 7, 14, 14);
        fill(0);
        text(label, LEGEND_TEXT_X, y + 5);
    }

    private void drawRecentLegendItem(int y, String label) {
        stroke(0);
        line(LEGEND_SYMBOL_X - 7, y - 7, LEGEND_SYMBOL_X + 7, y + 7);
        line(LEGEND_SYMBOL_X + 7, y - 7, LEGEND_SYMBOL_X - 7, y + 7);
        fill(0);
        text(label, LEGEND_TEXT_X, y + 5);
    }

    private void saveDemoFrameIfRequested() {
        if (SAVE_DEMO_FRAME && !demoFrameSaved && frameCount >= DEMO_FRAME_NUMBER) {
            saveFrame(DEMO_FRAME_FILE);
            demoFrameSaved = true;
            System.out.println("Imagem de demonstracao salva em " + DEMO_FRAME_FILE);
        }
    }

    public static void main(String[] args) {
        PApplet.main(new String[] { "module4.EarthquakeCityMap" });
    }

    private static class CartoLightMapProvider extends OpenStreetMap.GenericOpenStreetMapProvider {

        @Override
        public String[] getTileUrls(Coordinate coordinate) {
            String tile = getZoomString(coordinate);
            return new String[] {
                    "https://a.basemaps.cartocdn.com/light_all/" + tile + ".png",
                    "https://b.basemaps.cartocdn.com/light_all/" + tile + ".png",
                    "https://c.basemaps.cartocdn.com/light_all/" + tile + ".png"
            };
        }
    }
}
