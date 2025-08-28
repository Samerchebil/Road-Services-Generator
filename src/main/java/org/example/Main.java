package org.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RtaCoreGeneration generatorCore = new RtaCoreGeneration();
        RtaUiGeneration generatorUi = new RtaUiGeneration();


        try {
            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", "dir");
            String journeyType = askJourneyType(scanner);
            setProjectDirectory(scanner, processBuilder);
            String serviceName = generatorCore.generateJavaClassTemplate(scanner, processBuilder.directory().getPath(), journeyType);
            String ftlFile = generatorUi.generateFtlTemplate(scanner, processBuilder.directory().getPath(), journeyType);
            generatorCore.updateRoute(processBuilder.directory().getPath(), journeyType, ftlFile, serviceName);
            generatorUi.updateTemplatePath(processBuilder.directory().getPath(), journeyType, ftlFile);
            runProcess(processBuilder);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void setProjectDirectory(Scanner scanner, ProcessBuilder processBuilder) {
        System.out.print("Enter the project directory path: ");
        String dirPath = scanner.nextLine().trim();

        File workingDir = new File(dirPath);
        if (!workingDir.exists()) {
            throw new IllegalArgumentException("Directory does not exist: " + dirPath);
        }
        processBuilder.directory(workingDir);
    }

    private static String askJourneyType(Scanner scanner) {
        System.out.print("Enter Journey Type: ");
        return scanner.nextLine().trim();
    }

    private static void runProcess(ProcessBuilder processBuilder) throws IOException, InterruptedException {
        Process process = processBuilder.start();

        try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = errorReader.readLine()) != null) {
                System.err.println(line);
            }
        }

        int exitCode = process.waitFor();
        System.out.println("\nExited with code: " + exitCode);
    }

}
