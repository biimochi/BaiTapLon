import java.io.*;
import java.util.*;

public class DataLoader {
        // Doc file: moi dong la "x y" hoac "id x y"
        public static Cities[] load (String filePath) throws Exception {
            List<Cities> list = new ArrayList<>();

            BufferedReader br = new BufferedReader(new FileReader(filePath));
            String line;
            int id = 0;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("#")) continue;

                String[] parts = line.split("\\s+");
                double x, y;

                if (parts.length >= 3) {
                    // id x y
                    x = Double.parseDouble(parts[1]);
                    y = Double.parseDouble(parts[2]);
                } else {
                    // x y
                    x = Double.parseDouble(parts[0]);
                    y = Double.parseDouble(parts[1]);
                }

                list.add(new Cities(id, x, y, "C" + id));
                id++;
            }
            br.close();

            return list.toArray(new Cities[0]);
        }
}
