package com.yunxince.intelligentsoul;

import com.sun.jna.NativeLibrary;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;


@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = "com.yunxince")
@Slf4j
public class IntelligentSoulApplication {

    public static void main(String[] args) {
        String os = System.getProperty("os.name");
        //Windows操作系统
        if (os != null && os.toLowerCase().startsWith("windows")) {
            loadNativeLibrary("ucrtbased.dll");
            loadNativeLibrary("vcruntime140d.dll");
            loadNativeLibrary("vcruntime140_1d.dll");
            loadNativeLibrary("msvcp140d.dll");
            loadNativeLibrary("Windows_ShareLib.dll");
        }
        SpringApplication.run(IntelligentSoulApplication.class, args);
        System.out.println("12");
    }

    private static void loadNativeLibrary(String dllName) {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        // 这里了的例子是使用了 native 文件夹下多个文件类型为 xxx.dll 的文件
        try {
            Resource[] resources = resolver.getResources("native/**.dll");
            if (resources.length < 1) {
                throw new RuntimeException("NOT FOUND ANY DLL");
            }
            for (Resource resource : resources) {
                String fileName = resource.getFilename();
                if (fileName == null || !fileName.equals(dllName)) {
                    continue;
                }
                // 拷贝出来
                File targetFile = new File(dllName);
                try (InputStream input = resource.getInputStream()) {
                    // 将资源复制到目标文件
                    try (OutputStream outputStream = Files.newOutputStream(targetFile.toPath())) {
                        byte[] buffer = new byte[1024];
                        int bytesRead;
                        while ((bytesRead = input.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                    }
                    // 加载目标文件
                    NativeLibrary.getInstance(targetFile.getAbsolutePath());
                    log.info("[LOADING DLL] OK: {}", dllName);
                }
            }
        } catch (Exception e) {
            log.error("[LOADING DLL] ERROR: {}", dllName, e);
        }
    }
}
