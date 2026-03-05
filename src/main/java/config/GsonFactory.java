package config;

import com.google.gson.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GsonFactory {

    public static Gson createGson() {
        GsonBuilder builder = new GsonBuilder();

        // Adapters para LocalDate e LocalDateTime
        builder.registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE)));
        builder.registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE));

        builder.registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
        builder.registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) -> {
            String dateStr = json.getAsString();
            // Handle ISO 8601 with timezone (e.g., "2025-11-25T01:09:01.832Z")
            if (dateStr.contains("Z") || dateStr.contains("+") || dateStr.matches(".*[+-]\\d{2}:\\d{2}$")) {
                return java.time.ZonedDateTime.parse(dateStr, DateTimeFormatter.ISO_DATE_TIME).toLocalDateTime();
            }
            // Handle standard ISO local date time
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        });

        builder.setPrettyPrinting();

        return builder.create();
    }
}
