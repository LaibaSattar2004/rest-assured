package utils;

import com.opencsv.CSVReader;
import org.testng.annotations.DataProvider;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CsvDataProvider {

    @DataProvider(name = "csvUserIdProvider")
    public static Object[][] readUserIdsFromCsv() throws Exception {
        String path = "src/test/resources/testdata/user_ids.csv";
        CSVReader reader = new CSVReader(new FileReader(path));
        List<Object[]> data = new ArrayList<>();

        String[] line;
        boolean skipHeader = true;

        while ((line = reader.readNext()) != null) {
            if (skipHeader) {
                skipHeader = false;
                continue;
            }
            data.add(new Object[]{Integer.parseInt(line[0])});
        }

        reader.close();
        return data.toArray(new Object[0][0]);
    }
}