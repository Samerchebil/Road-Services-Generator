package org.example;

import lombok.NoArgsConstructor;

import java.io.*;
import java.util.Scanner;

@NoArgsConstructor
public class RtaCoreGeneration {

    private static final String SERVICE_BASE_SRC_PATH = "\\RTA-Core-Ext\\src\\main\\java\\ae\\gov\\sdg\\ext\\rta\\core\\services\\";
    private static final String CONFIG_BASE_SRC_PATH = "\\RTA-Core-Ext\\src\\main\\resources";


    public String generateJavaClassTemplate(Scanner scanner, String mainDir, String journeyType) {
        System.out.print("Enter the class name: ");
        String className = scanner.nextLine().trim();

        String dirPath = mainDir + SERVICE_BASE_SRC_PATH + journeyType + "\\service";
        File dir = new File(dirPath);

        if (!dir.exists()) {
            throw new IllegalArgumentException("Directory does not exist: " + dirPath);
        }

        File javaFile = new File(dir, className + ".java");

        try {
            if (javaFile.createNewFile()) {
                System.out.println("File created: " + javaFile.getAbsolutePath());
                writeClassContent(javaFile, className, journeyType);
                System.out.println("Class template written successfully.");
            } else {
                System.out.println("File already exists: " + javaFile.getAbsolutePath());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error while creating/writing the file: " + javaFile, e);
        }
        return className;
    }

    private void writeClassContent(File javaFile, String className, String journeyType) throws IOException {
        try (FileWriter writer = new FileWriter(javaFile)) {
            writer.write("package ae.gov.sdg.ext.rta.core.services." + journeyType + ".service;\n\n");
            writer.write("import ae.gov.digitaldubai.paperless.commons.exceptions.UserAuthenticationFailedException;\n");
            writer.write("import ae.gov.digitaldubai.paperless.journey.model.JourneyDTO;\n");
            writer.write("import ae.gov.digitaldubai.paperless.journey.service.JourneyExecutionContext;\n");
            writer.write("import ae.gov.sdg.ext.rta.core.journey.service.BaseMSJourneyService;\n");
            writer.write("import ae.gov.sdg.ext.rta.core.services.vehiclelicensecertificates.constants.VehiclelicenseCertificatesConstants;\n");
            writer.write("import lombok.extern.slf4j.Slf4j;\n");
            writer.write("import org.springframework.context.annotation.Scope;\n");
            writer.write("import org.springframework.stereotype.Service;\n\n");
            writer.write("import java.io.IOException;\n");
            writer.write("import java.util.HashMap;\n");
            writer.write("import java.util.Map;\n\n");
            writer.write("import static org.springframework.beans.factory.config.ConfigurableBeanFactory.SCOPE_PROTOTYPE;\n\n");

            writer.write("@Slf4j\n");
            writer.write("@Service\n");
            writer.write("@Scope(SCOPE_PROTOTYPE)\n");
            writer.write("public class " + className + " extends BaseMSJourneyService {\n\n");

            writer.write("    @Override\n");
            writer.write("    public JourneyDTO process(JourneyExecutionContext context)\n");
            writer.write("            throws IOException, UserAuthenticationFailedException {\n");
            writer.write("        Map<String, Object> map = new HashMap<>();\n");
            writer.write("        map.put(VehiclelicenseCertificatesConstants.LANG, context.getRequest().getLang());\n");
            writer.write("        return new JourneyDTO(\n");
            writer.write("                VehiclelicenseCertificatesConstants.VEHICLELICENSECERTIFICATES_CANCEL_JOURNEY_TEMPLATE_SCREEN,\n");
            writer.write("                map);\n");
            writer.write("    }\n");
            writer.write("}\n");
        }
    }


    public void updateRoute(String mainDir, String journeyType, String ftlScreenName, String serviceName) {
        String dirPath = mainDir + CONFIG_BASE_SRC_PATH + "\\routes";

        File dir = new File(dirPath);

        if (!dir.exists()) {
            throw new IllegalArgumentException("Project Resources does not exist: " + dirPath);
        }

        String fileName = "\\route-" + journeyType;
        File templateFile = new File(dir, fileName + ".json");

        if (!templateFile.exists()) {
            throw new IllegalArgumentException("Route does not exist: " + templateFile.getAbsolutePath());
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
            jsonContent += "\n  \"" + ftlScreenName + "\": \"ae.gov.sdg.ext.rta.core.services." + journeyType + ".service." + serviceName + "\"\n}";
            try (FileWriter writer = new FileWriter(templateFile)) {
                writer.write(jsonContent);
            }
            System.out.println("Route successfully appended to: " + templateFile.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Error while updating the Route: " + templateFile, e);
        }
    }


}
