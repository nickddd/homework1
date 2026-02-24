package com.example.homework.service;

import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ThumbnailService {

    private static final String THUMBNAIL_DIR = "./thumbnails/"; // 缩略图保存路径

    public List<String> createThumbnails(List<MultipartFile> files, Integer width, Integer height, String preset) throws IOException {
        List<String> generatedThumbnails = new ArrayList<>();

        if (preset != null) {
            switch (preset.toLowerCase()) {
                case "small":
                    width = 100;
                    height = 100;
                    break;
                case "medium":
                    width = 200;
                    height = 200;
                    break;
                case "large":
                    width = 400;
                    height = 400;
                    break;
                default:
                    break;
            }
        }

        // 处理上传的文件
        for (MultipartFile file : files) {
            String filename = saveFile(file);
            BufferedImage image = ImageIO.read(new File(THUMBNAIL_DIR + filename));
            BufferedImage resizedImage = resizeImage(image, width, height);

            String thumbnailFilename = FilenameUtils.getBaseName(filename) + "_thumbnail.jpg";
            String absolutePath = new File(".").getAbsolutePath();
            ImageIO.write(resizedImage, "jpg", new File(absolutePath + File.separator + "thumbnails" + File.separator + thumbnailFilename));

            generatedThumbnails.add(thumbnailFilename);
        }
        return generatedThumbnails;
    }

    public byte[] getThumbnail(String filename) throws IOException {
        File thumbnailFile = new File(THUMBNAIL_DIR + filename);
        return java.nio.file.Files.readAllBytes(thumbnailFile.toPath());
    }

    private String saveFile(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        File destFile = new File(THUMBNAIL_DIR + filename);

        File parentDir = destFile.getParentFile();
        if (!parentDir.exists()) {
            parentDir.mkdirs();  // 如果目录不存在，创建目录
        }

        String absolutePath = new File(".").getAbsolutePath();
        destFile = new File(absolutePath + File.separator + "thumbnails" + File.separator + filename);

        file.transferTo(destFile);
        return filename;
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int width, int height) {
        double aspectRatio = (double) originalImage.getWidth() / originalImage.getHeight();

        if (width > 0) {
            height = (int) (width / aspectRatio);
        } else if (height > 0) {
            width = (int) (height * aspectRatio);
        }

        Image tmp = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        resizedImage.getGraphics().drawImage(tmp, 0, 0, null);

        return resizedImage;
    }
}