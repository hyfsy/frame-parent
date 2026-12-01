
package io.github.hyfsy.frame.plugin.demo.traditional.plugin;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erkai-doc-gen")
public class ErkaiDocumentGenerateController {

    @RequestMapping("/extension")
    public void genExtension(@RequestParam(value = "config", required = false) String config,
        HttpServletResponse response) throws IOException {
        String[] args = parseArgs(config);
        ErkaiDocumentsGenerator.ErkaiDocumentOutput output = ErkaiDocumentsGenerator.main(args);
        writeFile(response, output.getExtensionFilePath());
        output.delete();
    }

    @RequestMapping("/message")
    public void genMessage(@RequestParam(value = "config", required = false) String config,
        HttpServletResponse response) throws IOException {
        String[] args = parseArgs(config);
        ErkaiDocumentsGenerator.ErkaiDocumentOutput output = ErkaiDocumentsGenerator.main(args);
        writeFile(response, output.getMessageFilePath());
        output.delete();
    }

    private String[] parseArgs(String config) {
        return config == null || config.isEmpty() ? new String[0] : new String[] {config};
    }

    private void writeFile(HttpServletResponse response, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        String fileName = URLEncoder.encode(path.getFileName().toString(), "UTF-8");
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        try (OutputStream os = response.getOutputStream()) {
            Files.copy(path, os);
        }
    }
}
