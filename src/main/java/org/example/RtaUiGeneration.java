package org.example;

import lombok.NoArgsConstructor;

import java.io.*;
import java.util.Scanner;


@NoArgsConstructor
public class RtaUiGeneration {

    private static final String FTL_BASE_SRC_PATH = "\\RTA-Ui-Ext\\src\\main\\resources\\templates\\";

    public  String generateFtlTemplate(Scanner scanner, String mainDir, String journeyType) {
        System.out.print("Enter the ftl file name: ");
        String fileName = scanner.nextLine().trim();

        String dirPath = mainDir + FTL_BASE_SRC_PATH + journeyType + "\\android\\latest";
        File dir = new File(dirPath);

        if (!dir.exists()) {
            throw new IllegalArgumentException("Directory does not exist: " + dirPath);
        }

        File ftlFile = new File(dir, fileName + ".ftl");

        try {
            if (ftlFile.createNewFile()) {
                System.out.println("File created: " + ftlFile.getAbsolutePath());
                writeFtlContent(ftlFile, fileName);
                System.out.println("FTL template written successfully.");
            } else {
                System.out.println("File already exists: " + ftlFile.getAbsolutePath());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error while creating/writing the file: " + ftlFile, e);
        }
        return fileName;
    }
    private static void writeFtlContent(File ftlFile, String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(ftlFile)) {
            writer.write("<@compress single_line=true>\n");
            writer.write("{\n");
            writer.write("    \"processId\": \"\",\n");
            writer.write("    \"name\": \"" + fileName + "\",\n");
            writer.write("    \"type\": \"sequence\",\n");
            writer.write("    \"backState\": \"LOCAL\",\n");
            writer.write("    \"screens\": [\n");
            writer.write("      {\n");
            writer.write("        \"processId\": \"\",\n");
            writer.write("        \"title\": \"Screen Title\",\n");
            writer.write("        \"name\": \"" + fileName + "\",\n");
            writer.write("        \"type\": \"screen\",\n");
            writer.write("        \"components\": [\n");
            writer.write("        ]\n");
            writer.write("      }\n");
            writer.write("    ]\n");
            writer.write("}\n");
            writer.write("</@compress>\n");
        }
    }
    public void updateTemplatePath(String mainDir, String journeyType, String screenName) {
        String dirPath = mainDir + FTL_BASE_SRC_PATH + "\\templatespath";
        File dir = new File(dirPath);

        if (!dir.exists()) {
            throw new IllegalArgumentException("Directory does not exist: " + dirPath);
        }

        String fileName = journeyType + "-template-path";
        File templateFile = new File(dir, fileName + ".json");

        if (!templateFile.exists()) {
            throw new IllegalArgumentException("File does not exist: " + templateFile.getAbsolutePath());
        }

        try {
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(templateFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }
            String jsonContent = content.toString().trim();
            if (jsonContent.endsWith("}")) {
                jsonContent = jsonContent.substring(0, jsonContent.length() - 1).trim();
            }
            if (!jsonContent.endsWith(",")) {
                jsonContent += ",";
            }
            jsonContent += "\n  \"" + screenName + "\": \"" + journeyType + "/\"\n}";
            try (FileWriter writer = new FileWriter(templateFile)) {
                writer.write(jsonContent);
            }
            System.out.println("Content successfully appended to: " + templateFile.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Error while updating the file: " + templateFile, e);
        }
    }

}
