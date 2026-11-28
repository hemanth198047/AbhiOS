package com.abhios.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IcsCodecTest {

    @Test
    void roundTripsEvents() {
        Instant start = Instant.parse("2026-11-28T09:30:00Z");
        Instant end = Instant.parse("2026-11-28T10:00:00Z");
        CalendarEvent event = new CalendarEvent(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                UUID.randomUUID(),
                "Deep work; focus",
                "Notes with\nnewline",
                start,
                end,
                false,
                CalendarEventType.FOCUS,
                null,
                Instant.now());

        String ics = IcsCodec.exportCalendar("Personal", List.of(event));
        assertTrue(ics.contains("BEGIN:VCALENDAR"));
        assertTrue(ics.contains("SUMMARY:Deep work\\; focus"));
        assertTrue(ics.contains("CATEGORIES:FOCUS"));

        List<IcsCodec.ParsedEvent> parsed = IcsCodec.parse(ics);
        assertEquals(1, parsed.size());
        assertEquals("Deep work; focus", parsed.get(0).title());
        assertEquals(start, parsed.get(0).startsAt());
        assertEquals(end, parsed.get(0).endsAt());
        assertEquals(CalendarEventType.FOCUS, parsed.get(0).type());
        assertTrue(parsed.get(0).notes().contains("newline"));
    }

    @Test
    void parsesAllDayAndUnfoldedLines() {
        String ics = """
                BEGIN:VCALENDAR
                VERSION:2.0
                BEGIN:VEVENT
                UID:abc@example.com
                DTSTART:20261201
                DTEND:20261202
                SUMMARY:Holiday
                 continued
                END:VEVENT
                END:VCALENDAR
                """;
        List<IcsCodec.ParsedEvent> parsed = IcsCodec.parse(ics);
        assertEquals(1, parsed.size());
        assertEquals("Holidaycontinued", parsed.get(0).title());
        assertEquals(Instant.parse("2026-12-01T00:00:00Z"), parsed.get(0).startsAt());
    }
}
