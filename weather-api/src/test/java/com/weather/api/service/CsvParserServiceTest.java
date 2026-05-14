package com.weather.api.service;

import com.weather.api.entity.WeatherRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CsvParserService")
class CsvParserServiceTest {

    private final CsvParserService parser = new CsvParserService();

    @TempDir
    Path tempDir;

    /** Writes a minimal CSV to a temp file and returns its path. */
    private String writeCsv(String... rows) throws IOException {
        Path file = tempDir.resolve("test.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("datetime_utc, _conds, _dewptm, _fog, _hail, _heatindexm, _hum, _precipm, _pressurem, _rain, _snow, _tempm, _thunder, _tornado, _vism, _wdird, _wdire, _wgustm, _windchillm, _wspdm\n");
        for (String row : rows) sb.append(row).append("\n");
        Files.writeString(file, sb.toString());
        return file.toString();
    }

    @Test
    @DisplayName("Parses a well-formed row correctly")
    void parsesWellFormedRow() throws Exception {
        String csv = writeCsv("20050615-11:00,Clear,15,0,0,38.0,55,,1005,0,0,33,0,0,6,180,South,,, 10.0");
        List<WeatherRecord> records = parser.parseCsv(csv);

        assertThat(records).hasSize(1);
        WeatherRecord r = records.get(0);
        assertThat(r.getYear()).isEqualTo(2005);
        assertThat(r.getMonth()).isEqualTo(6);
        assertThat(r.getDay()).isEqualTo(15);
        assertThat(r.getConditionDesc()).isEqualTo("Clear");
        assertThat(r.getTemperature()).isEqualTo(33.0);
        assertThat(r.getHumidity()).isEqualTo(55.0);
        assertThat(r.getPressure()).isEqualTo(1005.0);
        assertThat(r.getHeatIndex()).isEqualTo(38.0);
    }

    @Test
    @DisplayName("Treats -9999 pressure sentinel as null")
    void treatsSentinelAsNull() throws Exception {
        String csv = writeCsv("20050615-11:00,Fog,15,0,0,,55,,-9999,0,0,28,0,0,,0,North,,,");
        List<WeatherRecord> records = parser.parseCsv(csv);

        assertThat(records.get(0).getPressure()).isNull();
    }

    @Test
    @DisplayName("Parses multiple rows in sequence")
    void parsesMultipleRows() throws Exception {
        String csv = writeCsv(
            "19961101-11:00,Smoke,9,0,0,,27,,1010,0,0,30,0,0,5,280,West,,,7.4",
            "19961101-12:00,Smoke,10,0,0,,32,,-9999,0,0,28,0,0,,0,North,,,"
        );
        List<WeatherRecord> records = parser.parseCsv(csv);
        assertThat(records).hasSize(2);
    }

    @Test
    @DisplayName("Skips blank condition and returns null")
    void blankConditionIsNull() throws Exception {
        String csv = writeCsv("20050615-11:00,,15,0,0,,55,,1005,0,0,33,0,0,6,180,South,,,10.0");
        List<WeatherRecord> records = parser.parseCsv(csv);
        assertThat(records.get(0).getConditionDesc()).isNull();
    }

    @Test
    @DisplayName("Skips a malformed row gracefully without throwing")
    void skipsMalformedRow() throws Exception {
        String csv = writeCsv(
            "INVALID_ROW",  // too few columns → skipped
            "20050615-11:00,Clear,15,0,0,,55,,1005,0,0,33,0,0,6,180,South,,,10.0"
        );
        // Should not throw; the bad row is silently skipped
        List<WeatherRecord> records = parser.parseCsv(csv);
        assertThat(records).hasSize(1);
    }
}
