package com.bidforsure.tools.utils;


import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public class FileUtils {

    public static byte[] compressFile(byte[] data) {
        Deflater deflater = new Deflater();
        try {
            deflater.setLevel(Deflater.BEST_COMPRESSION);
            deflater.setInput(data);
            deflater.finish();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
            byte[] tmp = new byte[4 * 1024];

            while (!deflater.finished()) {
                int size = deflater.deflate(tmp);
                outputStream.write(tmp, 0, size);
            }
            return outputStream.toByteArray();
        } finally {
            deflater.end();
        }
    }


    public static byte[] decompressFile(byte[] data) {
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(data);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
            byte[] tmp = new byte[4 * 1024];

            while (!inflater.finished()) {
                int count = inflater.inflate(tmp);
                outputStream.write(tmp, 0, count);
            }
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to decompress data", e);
        } finally {
            inflater.end();
        }

    }

    public static String fileName(String fileName){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd-hh:mm:ss:SSS");
        LocalDateTime now = LocalDateTime.now();
        String dateTimeToken = dtf.format(now).replaceAll("-","").replaceAll(":","");
        String fileExt = fileName.substring(fileName.lastIndexOf("."));
        return dateTimeToken+fileExt;
    }
}
