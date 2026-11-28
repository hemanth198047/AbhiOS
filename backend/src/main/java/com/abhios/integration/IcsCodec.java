package com.abhios.integration;

import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventType;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Minimal RFC 5545 subset for AbhiOS calendar interchange — no third-party dependency. */
public final class IcsCodec {

    private static final DateTimeFormatter UTC =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private IcsCodec() {}

    public static String exportCalendar(String workspaceName, List<CalendarEvent> events) {
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\r\n");
        sb.append("VERSION:2.0\r\n");
        sb.append("PRODID:-//AbhiOS//Calendar//EN\r\n");
        sb.append("CALSCALE:GREGORIAN\r\n");
        sb.append("X-WR-CALNAME:").append(escape(workspaceName)).append("\r\n");
        for (CalendarEvent e : events) {
            sb.append("BEGIN:VEVENT\r\n");
            sb.append("UID:").append(e.getId()).append("@abhios\r\n");
            sb.append("DTSTAMP:").append(UTC.format(Instant.now())).append("\r\n");
            sb.append("DTSTART:").append(UTC.format(e.getStartsAt())).append("\r\n");
            sb.append("DTEND:").append(UTC.format(e.getEndsAt())).append("\r\n");
            sb.append("SUMMARY:").append(escape(e.getTitle())).append("\r\n");
            if (e.getNotes() != null && !e.getNotes().isBlank()) {
                sb.append("DESCRIPTION:").append(escape(e.getNotes())).append("\r\n");
            }
            sb.append("CATEGORIES:").append(e.getEventType().name()).append("\r\n");
            sb.append("END:VEVENT\r\n");
        }
        sb.append("END:VCALENDAR\r\n");
        return sb.toString();
    }

    public record ParsedEvent(String uid, String title, String notes, Instant startsAt, Instant endsAt, CalendarEventType type) {}

    public static List<ParsedEvent> parse(String ics) {
        List<ParsedEvent> out = new ArrayList<>();
        if (ics == null || ics.isBlank()) {
            return out;
        }
        String normalized = ics.replace("\r\n", "\n").replace("\r", "\n");
        // Unfold continued lines (RFC 5545)
        normalized = normalized.replaceAll("\n[ \t]", "");
        String[] lines = normalized.split("\n");
        String uid = null;
        String summary = null;
        String description = null;
        Instant start = null;
        Instant end = null;
        CalendarEventType type = CalendarEventType.EVENT;
        boolean inEvent = false;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.equalsIgnoreCase("BEGIN:VEVENT")) {
                inEvent = true;
                uid = null;
                summary = null;
                description = null;
                start = null;
                end = null;
                type = CalendarEventType.EVENT;
                continue;
            }
            if (!inEvent) {
                continue;
            }
            if (line.equalsIgnoreCase("END:VEVENT")) {
                if (summary != null && start != null && end != null && end.isAfter(start)) {
                    out.add(new ParsedEvent(
                            uid == null ? UUID.randomUUID().toString() : uid,
                            summary,
                            description,
                            start,
                            end,
                            type));
                }
                inEvent = false;
                continue;
            }
            int idx = line.indexOf(':');
            if (idx < 0) {
                continue;
            }
            String name = line.substring(0, idx).toUpperCase(Locale.ROOT);
            // strip params e.g. DTSTART;TZID=...
            int semi = name.indexOf(';');
            if (semi >= 0) {
                name = name.substring(0, semi);
            }
            String value = unescape(line.substring(idx + 1).trim());
            switch (name) {
                case "UID" -> uid = value;
                case "SUMMARY" -> summary = value;
                case "DESCRIPTION" -> description = value;
                case "DTSTART" -> start = parseDateTime(value);
                case "DTEND" -> end = parseDateTime(value);
                case "CATEGORIES" -> {
                    try {
                        type = CalendarEventType.valueOf(value.split(",")[0].trim().toUpperCase(Locale.ROOT));
                    } catch (Exception ignored) {
                        type = CalendarEventType.EVENT;
                    }
                }
                default -> {
                }
            }
        }
        return out;
    }

    private static Instant parseDateTime(String value) {
        String v = value.trim();
        if (v.length() == 8) {
            // all-day YYYYMMDD → start of day UTC
            return Instant.parse(
                    v.substring(0, 4) + "-" + v.substring(4, 6) + "-" + v.substring(6, 8) + "T00:00:00Z");
        }
        if (v.endsWith("Z") && v.length() >= 15) {
            String compact = v;
            return Instant.parse(
                    compact.substring(0, 4)
                            + "-"
                            + compact.substring(4, 6)
                            + "-"
                            + compact.substring(6, 8)
                            + "T"
                            + compact.substring(9, 11)
                            + ":"
                            + compact.substring(11, 13)
                            + ":"
                            + compact.substring(13, 15)
                            + "Z");
        }
        // Fallback: treat as ISO-8601 if already
        return Instant.parse(v);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\,", ",").replace("\\;", ";").replace("\\\\", "\\");
    }
}
