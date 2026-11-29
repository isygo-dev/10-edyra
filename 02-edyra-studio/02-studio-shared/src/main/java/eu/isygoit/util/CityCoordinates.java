package eu.isygoit.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * City centroids used to place students on the location map without geocoding their street address (which
 * would mean sending exact home addresses to a third party). Matching ignores case, accents and surrounding
 * spaces, so "Mérignac" and "merignac" are the same city. Cities that are not listed have no position and only
 * appear in the lists.
 */
public final class CityCoordinates {

    private static final Map<String, Position> BY_CITY = Map.ofEntries(
            // Bordeaux area
            entry("Bordeaux", 44.8378, -0.5792),
            entry("Merignac", 44.8430, -0.6450),
            entry("Pessac", 44.8060, -0.6320),
            entry("Talence", 44.8040, -0.5910),
            entry("Begles", 44.8070, -0.5500),
            entry("Le Bouscat", 44.8660, -0.5980),
            // France, main cities
            entry("Paris", 48.8566, 2.3522),
            entry("Lyon", 45.7640, 4.8357),
            entry("Marseille", 43.2965, 5.3698),
            entry("Toulouse", 43.6047, 1.4442),
            entry("Nice", 43.7102, 7.2620),
            entry("Nantes", 47.2184, -1.5536),
            entry("Strasbourg", 48.5734, 7.7521),
            entry("Montpellier", 43.6108, 3.8767),
            entry("Lille", 50.6292, 3.0573),
            entry("Rennes", 48.1173, -1.6778),
            // Tunisia, main cities
            entry("Tunis", 36.8065, 10.1815),
            entry("Ariana", 36.8665, 10.1647),
            entry("Ben Arous", 36.7531, 10.2189),
            entry("La Marsa", 36.8782, 10.3247),
            entry("Sfax", 34.7406, 10.7603),
            entry("Sousse", 35.8256, 10.6369),
            entry("Nabeul", 36.4513, 10.7357),
            entry("Bizerte", 37.2744, 9.8739),
            entry("Monastir", 35.7643, 10.8113),
            entry("Gabes", 33.8815, 10.0982),
            entry("Casablanca", 33.5731, -7.5898),
            entry("Rabat", 34.0209, -6.8416));

    private CityCoordinates() {
    }

    /**
     * The centroid of a city, if it is a known one.
     */
    public static Optional<Position> find(String city) {
        if (city == null || city.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_CITY.get(normalize(city)));
    }

    private static Map.Entry<String, Position> entry(String city, double latitude, double longitude) {
        return Map.entry(normalize(city), new Position(latitude, longitude));
    }

    private static String normalize(String city) {
        String decomposed = Normalizer.normalize(city.trim(), Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    /**
     * A latitude/longitude pair in degrees.
     */
    public record Position(double latitude, double longitude) {
    }
}
