package com.itelg.texin.in.parser;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.itelg.texin.domain.Cell;
import com.itelg.texin.domain.Row;
import com.itelg.texin.domain.exception.ParsingFailedException;

class UnevenRowsTest
{
    @Test
    void missingTrailingCellsAreAccessibleByHeader() throws ParsingFailedException
    {
        List<Row> rows = parse(new CsvFileParser(), "id;name;city\n1\n2;;\n".getBytes(StandardCharsets.UTF_8));

        assertThat(rows).hasSize(2);
        for (Row row : rows)
        {
            assertThat(row.getCellsAsMap()).containsEntry("name", "").containsEntry("city", "");
        }
    }

    @Test
    void cellsBeyondTheLastHeaderKeepTheirPositionAndValue() throws ParsingFailedException
    {
        List<Row> rows = parse(new TxtFileParser(), "id\n1\tA\tB\n2\n".getBytes(StandardCharsets.UTF_8));

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).getCells()).extracting(Cell::getColumnNumber).containsExactly(1, 2, 3);
        assertThat(rows.get(0).getCells()).extracting(Cell::getColumnHeader).containsExactly("id", "", "");
        assertThat(rows.get(0).getCells()).extracting(Cell::getValue).containsExactly("1", "A", "B");
        assertThat(rows.get(1).getCells()).hasSize(1);
    }

    @Test
    void spreadsheetRowsCanHaveMissingHeadersAndTrailingCells() throws IOException, ParsingFailedException
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (XSSFWorkbook workbook = new XSSFWorkbook())
        {
            XSSFSheet sheet = workbook.createSheet();
            XSSFRow header = sheet.createRow(0);
            header.createCell(0).setCellValue("id");
            header.createCell(2).setCellValue(" city ");
            sheet.createRow(1).createCell(0).setCellValue(1);
            XSSFRow longer = sheet.createRow(2);
            longer.createCell(1).setCellValue("A");
            longer.createCell(3).setCellValue(true);
            workbook.write(output);
        }

        List<Row> rows = parse(new XlsxFileParser(), output.toByteArray());

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).getCellsAsMap()).containsEntry("id", 1L).containsEntry("city", "");
        assertThat(rows.get(1).getCells()).extracting(Cell::getColumnHeader).containsExactly("id", "", "city", "");
        assertThat(rows.get(1).getCells()).extracting(Cell::getValue).containsExactly("", "A", "", true);
    }

    private static List<Row> parse(FileParser parser, byte[] input) throws ParsingFailedException
    {
        List<Row> rows = new ArrayList<>();
        parser.setRowParsedListener(rows::add);
        parser.parse(new ByteArrayInputStream(input));
        return rows;
    }
}
