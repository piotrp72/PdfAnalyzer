package pl.com.otos;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class PdfAnalyzerApp {

    private static final String PATH = "C:\\Private\\Otos\\Księgowość\\Potwierdzenia";
    private static final String RESULT = "\\result\\";

    public static void main(String[] args) throws IOException {
        Path directory = Paths.get(PATH);

        try (Stream<Path> paths = Files.list(directory)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".pdf"))
                    .forEach(PdfAnalyzerApp::processPdf);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private record Result(String okres, String formularz, Boolean save) {
    }

    private static void processPdf(Path pdfPath) {

        System.out.println("Przetwarzam plik: " + pdfPath.getFileName());

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {
            document.setAllSecurityToBeRemoved(true);

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);

            String fullText = stripper.getText(document);
            String[] lines = fullText.split("\\R");

            createNewFiles(lines, document);

        } catch (Exception e) {
            System.err.println("Błąd dla pliku: " + pdfPath.getFileName());
            e.printStackTrace();
        }
    }

    private static void createNewFiles(String[] lines, PDDocument document) throws IOException {
        Result result;
        result = processVAT7Files(lines);

        if (!result.save) {
            result =processPPEFiles(lines);
        }

        if (!result.save) {
            result =processZUSFiles(lines);
        }

        if (result.save()) {
            document.setAllSecurityToBeRemoved(true);
            document.save(PATH + RESULT + result.formularz() + result.okres() + ".pdf");
        }
    }

    private static Result processVAT7Files(String[] lines) {
        String okres = "";
        String formularz = "";
        Boolean save = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("VAT-7")) {
                formularz = "VAT7";
                save = true;
                break;
            }
        }

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("Okres płatności : ")) {
                okres = line.trim().substring(18);
                break;
            }
        }
        return new Result(okres, formularz, save);
    }

    private static Result processPPEFiles(String[] lines) {
        String okres = "";
        String formularz = "";
        Boolean save = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("PPE")) {
                formularz = "PPE";
                save = true;
                break;
            }
        }

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("Okres płatności : ")) {
                okres = line.trim().substring(18);
                break;
            }
        }
        return new Result(okres, formularz, save);
    }

    private static Result processZUSFiles(String[] lines) {
        String okres = "";
        String formularz = "";
        Boolean save = false;
        String miesiac = "";
        String rok = "";

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("ZUS")) {
                formularz = "ZUS";
                save = true;
                break;
            }
        }

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains("SKŁADKA ")) {
                miesiac = line.trim().substring(8,10);
                rok = line.trim().substring(13);
                okres = rok+"M"+miesiac;
                break;
            }
        }
        return new Result(okres, formularz, save);
    }
}