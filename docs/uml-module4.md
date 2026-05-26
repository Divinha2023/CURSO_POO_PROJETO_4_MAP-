# Module 4 UML

```mermaid
classDiagram
    Marker <|.. AbstractMarker
    AbstractMarker <|-- SimplePointMarker
    SimplePointMarker <|-- EarthquakeMarker
    SimplePointMarker <|-- CityMarker
    EarthquakeMarker <|-- LandQuakeMarker
    EarthquakeMarker <|-- OceanQuakeMarker

    class Marker {
        <<interface>>
    }

    class AbstractMarker {
        <<abstract>>
    }

    class EarthquakeMarker {
        <<abstract>>
        +draw(PGraphics pg, float x, float y)
        #drawEarthquake(PGraphics pg, float x, float y)
        +isOnLand()
        +threatCircle()
    }

    class LandQuakeMarker {
        +drawEarthquake(PGraphics pg, float x, float y)
    }

    class OceanQuakeMarker {
        +drawEarthquake(PGraphics pg, float x, float y)
    }

    class CityMarker {
        +draw(PGraphics pg, float x, float y)
    }
```
