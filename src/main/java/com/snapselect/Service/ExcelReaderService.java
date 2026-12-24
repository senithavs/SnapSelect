
package com.snapselect.Service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelReaderService {

    public List<String> readSelectedPhotoNumbers(File excelFile)
            throws Exception {

        List<String> photoNumbers = new ArrayList<>();

        try (FileInputStream inputStream =
                     new FileInputStream(excelFile);

             Workbook workbook =
                     WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            DataFormatter formatter = new DataFormatter();

            // Start from row 1 because row 0 contains the heading
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                Cell cell = row.getCell(0);

                if (cell == null) {
                    continue;
                }

                String photoNumber =
                        formatter.formatCellValue(cell).trim();

                if (!photoNumber.isEmpty()) {
                    photoNumbers.add(photoNumber);
                }
            }
        }

        return photoNumbers;
    }
}
