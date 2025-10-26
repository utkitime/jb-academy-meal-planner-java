package mealplanner;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public class FileService {

    public void exportIngredientsToFile(String filename,
                                        Map<String, Long> ingredients) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            for (Map.Entry<String, Long> entry :
                    ingredients.entrySet()) {
                if (entry.getValue() > 1) {
                    writer.write(entry.getKey() + " x" + entry.getValue() + "\n");
                } else {
                    writer.write(entry.getKey() + "\n");
                }
            }
        }
    }
}

