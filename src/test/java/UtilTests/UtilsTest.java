package UtilTests;

import org.junit.jupiter.api.Test;
import util.utils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {
    @Test
    void getNiceDateTime() {
        assertEquals( "27 NOVEMBER 2024, at 02:01:04", utils.getNiceDateTime(LocalDateTime.parse("2024-11-27T02:01:04")));
        assertEquals( "1 JULY 2024, at 21:23:24", utils.getNiceDateTime(LocalDateTime.parse("2024-07-01T21:23:24")));
    }
}