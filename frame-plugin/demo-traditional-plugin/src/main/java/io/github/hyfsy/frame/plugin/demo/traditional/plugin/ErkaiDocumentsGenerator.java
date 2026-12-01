package io.github.hyfsy.frame.plugin.demo.traditional.plugin;

import java.util.Arrays;

public class ErkaiDocumentsGenerator {

    public static ErkaiDocumentOutput main(String[] args) {
        System.out.println(Arrays.toString(args));
        return new ErkaiDocumentOutput();
    }

    public static class ErkaiDocumentOutput {
        public String getMessageFilePath() {
            return "C:\\Users\\user\\Desktop\\test.txt";
        }
        public String getExtensionFilePath() {
            return "C:\\Users\\user\\Desktop\\test_new.txt";
        }

        public void delete() {
            System.out.println("delete success");
        }
    }
}
